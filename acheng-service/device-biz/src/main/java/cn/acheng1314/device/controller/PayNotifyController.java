package cn.acheng1314.device.controller;

import cn.acheng1314.device.constant.PayStatusEnum;
import cn.acheng1314.device.entity.PayInfo;
import cn.acheng1314.device.pay.BusinessPayTypeFactory;
import cn.acheng1314.device.pay.BusinessPayTypeService;
import cn.acheng1314.device.service.IPayInfoService;
import cn.acheng1314.device.vo.BuyInfoVO;
import cn.acheng1314.operator.constant.DeviceResourcesEnum;
import cn.acheng1314.pay.callback.PayCallBackUtil;
import cn.acheng1314.pay.config.AliPayConfig;
import cn.acheng1314.pay.config.WxPayConfig;
import cn.acheng1314.pay.enums.AliPayStatusEnum;
import cn.acheng1314.pay.enums.SignTypeEnum;
import cn.acheng1314.pay.kit.AliPayApi;
import cn.acheng1314.pay.kit.WxPayKit;
import cn.acheng1314.pay.utils.HttpKit;
import com.alibaba.fastjson.JSONObject;
import com.alipay.api.AlipayApiException;
import com.alipay.api.internal.util.AlipaySignature;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.Environment;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

/**
 * 支付回调处理
 */
@Slf4j
@RestController
@RequestMapping("/pay/notify")
public class PayNotifyController {

    @Autowired
    private WxPayConfig wxPayConfig;

    @Autowired
    private AliPayConfig aliPayConfig;

    @Autowired
    private AliPayApi aliPayApi;

    @Autowired
    private IPayInfoService payInfoService;

    @Autowired
    private Environment env;

    @Autowired
    private BusinessPayTypeFactory businessPayTypeFactory;


    /**
     * 微信回调处理
     */
    @RequestMapping(value = "/wx", method = {RequestMethod.POST, RequestMethod.GET})
    public String wx(HttpServletRequest request) {
        try {
            String xmlMsg = HttpKit.readData(request);
            log.info("支付通知=" + xmlMsg);
            Map<String, String> xml = new HashMap<String, String>(2);
            xml.put("return_code", "SUCCESS");
            Map<String, String> params = WxPayKit.xmlToMap(xmlMsg);

            String returnCode = params.get("return_code");

            // 注意重复通知的情况，同一订单号可能收到多次通知，请注意一定先判断订单状态
            // 注意此处签名方式需与统一下单的签名类型一致
            if (WxPayKit.verifyNotify(params, wxPayConfig.getPayMchKey(), SignTypeEnum.HMACSHA256)) {
                if (WxPayKit.codeIsOk(returnCode)) {
                    // 更新订单信息
                    String outTradeNo = params.get("out_trade_no");
                    PayInfo payInfo = payInfoService.queryOrderByTradeNo(outTradeNo);
                    if (null == payInfo) {
                        log.info("微信支付订单不存在");
                        xml.put("return_code", "FAIL");
                        return WxPayKit.toXml(xml);
                    }
                    BusinessPayTypeService route = businessPayTypeFactory.route(DeviceResourcesEnum.checkCode(payInfo.getPayType()));
                    if (route == null) {
                        log.info("微信回调-----未找到支付类型:{}, 订单号:{}", payInfo.getPayType(), payInfo.getOrderNo());
                        xml.put("return_code", "FAIL");
                        return WxPayKit.toXml(xml);
                    }
                    if (payInfo.getPayStatus().equals(PayStatusEnum.PAY_SUCCESS.getCode()) || payInfo.getPayStatus().equals(PayStatusEnum.PAY_FAIL.getCode())) {
                        log.info("微信回调-----订单:{}状态为成功或者失败, 无需处理", payInfo.getOrderNo());
                        xml.put("return_code", "FAIL");
                        return WxPayKit.toXml(xml);
                    }
                    payInfo.setPayStatus(PayStatusEnum.PAY_SUCCESS.getCode());
                    route.saveSuccessOrder(payInfo);
                    // 发送通知
                    xml.put("return_msg", "OK");
                    return WxPayKit.toXml(xml);
                }
            }
            return WxPayKit.toXml(xml);
        }catch (Exception e){
            log.info("微信支付回调异常", e);
            return null;
        }
    }

    /**
     * 支付宝回调处理
     */
    @RequestMapping(value = "/alipay", method = {RequestMethod.POST, RequestMethod.GET})
    public String alipay(HttpServletRequest request) {
        try {
            Map<String, String> params = aliPayApi.toMap(request);
            log.info("支付宝回调处理返回参数：{}", JSONObject.toJSONString(params));
            boolean verifyResult = true;
            if (Arrays.asList(env.getActiveProfiles()).contains("prod")) {
                verifyResult = AlipaySignature.rsaCheckV1(params, aliPayConfig.getPublicKey(), "UTF-8", "RSA2");
            }
            if (verifyResult) {
                String trade_status = params.get("trade_status");
                String outTradeNo = params.get("out_trade_no");
                PayInfo payInfo = payInfoService.queryOrderByTradeNo(outTradeNo);
                if (null == payInfo) {
                    log.info("支付订单不存在");
                    return "failure";
                }
                Integer payStatus = payInfo.getPayStatus();
                if (PayStatusEnum.PAY_SUCCESS.getCode().equals(payStatus) || PayStatusEnum.PAY_FAIL.getCode().equals(payStatus)) {
                    log.info("订单已支付成功或支付失败，无须处理！");
                    return PayCallBackUtil.ALIPAY_CALLBACK_RETURN;
                }
                DeviceResourcesEnum deviceResourcesEnum = DeviceResourcesEnum.checkCode(payInfo.getPayType());
                //查询购买记录信息
                BuyInfoVO buyInfo = payInfoService.queryBuyInfo(payInfo.getId(), deviceResourcesEnum.getCode());
                if (null == buyInfo) {
                    log.info("购买记录不存在！");
                    return "failure";
                }
                String deviceTag = buyInfo.getDeviceTag();
//                Integer regionId = buyInfo.getRegionId();
                String couponIds = buyInfo.getCouponIds();
                if (AliPayStatusEnum.TRADE_SUCCESS.name().equals(trade_status)) {
                    log.info("支付成功：{}", trade_status);
//                    if (DeviceResourcesEnum.VOICE.getCode().equals(deviceResourcesEnum.getCode())) {
//                        //更新支付状态，更改余额数据，
//                        payInfo.setPayStatus(PayStatusEnum.PAY_SUCCESS.getCode());
////                        payInfoService.paySuccessAndUpdateVoiceBalance(payInfo, deviceTag,
////                                regionId);
//                    } else {
//                        log.info("网盘");
//                        //更新支付状态，更改余额数据，
//                        payInfo.setPayStatus(PayStatusEnum.PAY_SUCCESS.getCode());
//                        payInfo.setPayOrderNo(outTradeNo);
////                        payInfoService.paySuccessAndUpdateSkydriveBalance(payInfo, deviceTag,
////                                deviceResourcesEnum.getCode(), regionId);
//                    }
                    BusinessPayTypeService route = businessPayTypeFactory.route(DeviceResourcesEnum.checkCode(payInfo.getPayType()));
                    if (route == null) {
                        log.info("微信回调-----未找到支付类型:{}, 订单号:{}", payInfo.getPayType(), payInfo.getOrderNo());
                        return "failure";
                    }
                    payInfo.setPayStatus(PayStatusEnum.PAY_SUCCESS.getCode());
                    route.saveSuccessOrder(payInfo);
                    return PayCallBackUtil.ALIPAY_CALLBACK_RETURN;
                } else if (AliPayStatusEnum.TRADE_CLOSED.name().equals(trade_status)) {
                    log.info("交易关闭：{}", trade_status);
                    payInfo.setPayStatus(PayStatusEnum.PAY_FAIL.getCode());
                    payInfo.setPayOrderNo(outTradeNo);
                    //修改使用状态为未使用
                    payInfoService.payFailAndUpdateCouponInfo(payInfo, deviceTag, couponIds, deviceResourcesEnum.getCode());
                    return PayCallBackUtil.ALIPAY_CALLBACK_RETURN;
                } else {
                    log.info("交易状态为：{}", trade_status);
                }
                return PayCallBackUtil.ALIPAY_CALLBACK_RETURN;
            } else {
                log.info("验签失败！");
                return "failure";
            }
        } catch (AlipayApiException e) {
            log.error("支付宝回调处理异常", e);
            return "failure";
        }
    }
//
//    @RequestMapping("test")
//    public void test(){
//        PayInfo payInfo = new PayInfo();
//        payInfo.setMealSize(1000000);
//        payInfo.setTimeLength(10000);
//        payInfo.setPayOrderNo("5e9d1e2d026077d886d8bba15c875900");
//        payInfo.setPayStatus(2);
//        payInfoService.paySuccessAndUpdateSkydriveBalance(payInfo, "34", "LOCAL", 5);
//    }

}
