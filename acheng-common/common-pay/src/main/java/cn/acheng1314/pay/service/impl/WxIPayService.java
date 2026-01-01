package cn.acheng1314.pay.service.impl;

import acheng1314.cn.exceptions.ForbiddenException;
import cn.acheng1314.pay.config.WxPayConfig;
import cn.acheng1314.pay.enums.SignTypeEnum;
import cn.acheng1314.pay.enums.TradeTypeEnum;
import cn.acheng1314.pay.kit.WxPayApi;
import cn.acheng1314.pay.kit.WxPayKit;
import cn.acheng1314.pay.model.OrderReturnInfo;
import cn.acheng1314.pay.model.PayOrderModel;
import cn.acheng1314.pay.model.UnifiedOrderModel;
import cn.acheng1314.pay.service.IPayService;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Map;

/**
 * 微信支付类
 */
@Slf4j
@Component
public class WxIPayService implements IPayService {

    @Autowired
    private WxPayConfig wxPayConfig;

    /**
     * app支付
     *
     * @return
     */
    @Override
    @SneakyThrows
    public JSONObject appPay(PayOrderModel model) {
        String reqName = "app支付";
        Map<String, String> result = this.requestToWx(model.getBody(), model.getExt(), model.getOutTradeNo(), model.getTradeAmt().setScale(0, BigDecimal.ROUND_HALF_UP).toString(), model.getIp(), reqName, TradeTypeEnum.APP);
        OrderReturnInfo returnInfo = JSONObject.parseObject(JSONObject.toJSONString(result), OrderReturnInfo.class);
        // 以下字段在 return_code 和 result_code 都为 SUCCESS 的时候有返回
        String prepayId = returnInfo.getPrepay_id();
        Map<String, String> packageParams = WxPayKit.appPrepayIdCreateSign(wxPayConfig.getAppId(), wxPayConfig.getMchId(), prepayId,
                wxPayConfig.getPayMchKey(), SignTypeEnum.HMACSHA256);
        String jsonStr = JSON.toJSONString(packageParams);
        JSONObject res = new JSONObject();
        res.put("packageParams", jsonStr);
        res.put("outTradeNo", model.getOutTradeNo());
        return res;
    }


    /**
     * 扫码支付
     *
     * @return
     */
    @Override
    @SneakyThrows
    public JSONObject scanCodePay(PayOrderModel model) {
        String reqName = "扫码支付";
        Map<String, String> result = this.requestToWx(model.getBody(), model.getExt(),
                model.getOutTradeNo(), model.getTradeAmt().setScale(0, BigDecimal.ROUND_HALF_UP).toString(), model.getIp(), reqName, TradeTypeEnum.NATIVE);
        OrderReturnInfo returnInfo = JSONObject.parseObject(JSONObject.toJSONString(result), OrderReturnInfo.class);
        JSONObject res = new JSONObject();
        res.put("codeUrl", returnInfo.getCode_url());
        res.put("outTradeNo", model.getOutTradeNo());
        return res;
    }

    /**
     * 请求微信
     *
     * @param body       商品描述
     * @param attach     扩展参数
     * @param outTradeNo 商户订单号
     * @param totalFee   总金额 单位：分
     * @param ip         终端ip
     * @param reqName    请求名称
     * @return
     */
    @SneakyThrows
    private Map<String, String> requestToWx(String body, String attach, String outTradeNo, String totalFee
            , String ip, String reqName, TradeTypeEnum tradeTypeEnum) {
        Map<String, String> params = UnifiedOrderModel
                .builder()
                .appid(wxPayConfig.getAppId())
                .mch_id(wxPayConfig.getMchId())
                .nonce_str(WxPayKit.generateStr())
                //支付名称
                .body(body)
                //扩展参数
                .attach(attach)
                .out_trade_no(outTradeNo)
                //总金额 单位：分
                .total_fee(totalFee)
                .spbill_create_ip(ip)
                .notify_url(wxPayConfig.getNotifyUrl())
                .trade_type(tradeTypeEnum.getTradeType())
                .build()
                .createSign(wxPayConfig.getPayMchKey(), SignTypeEnum.HMACSHA256);
        String xmlResult = WxPayApi.pushOrder(false, params);
        log.info("微信【" + reqName + "】统一下单返回结果：{}", xmlResult);
        Map<String, String> result = WxPayKit.xmlToMap(xmlResult);
        String returnCode = result.get("return_code");
        String returnMsg = result.get("return_msg");
        if (!WxPayKit.codeIsOk(returnCode)) {
            throw new ForbiddenException(returnMsg);
        }
        String resultCode = result.get("result_code");
        if (!WxPayKit.codeIsOk(resultCode)) {
            throw new ForbiddenException(returnMsg);
        }
        return result;
    }

}
