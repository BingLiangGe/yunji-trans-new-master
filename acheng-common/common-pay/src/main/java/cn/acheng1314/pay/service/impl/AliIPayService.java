package cn.acheng1314.pay.service.impl;

import acheng1314.cn.exceptions.ForbiddenException;
import acheng1314.cn.exceptions.ValidFailedException;
import cn.acheng1314.pay.config.AliPayConfig;
import cn.acheng1314.pay.kit.AliPayApi;
import cn.acheng1314.pay.model.PayOrderModel;
import cn.acheng1314.pay.service.IPayService;
import com.alibaba.fastjson.JSONObject;
import com.alipay.api.domain.AlipayTradeAppPayModel;
import com.alipay.api.domain.AlipayTradePrecreateModel;
import com.alipay.api.response.AlipayTradeAppPayResponse;
import com.alipay.api.response.AlipayTradePrecreateResponse;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Slf4j
@Component
public class AliIPayService implements IPayService {

    @Autowired
    private AliPayConfig aliPayConfig;

    @Autowired
    private AliPayApi aliPayApi;

    private static final String PRODUCT_CODE = "QUICK_MSECURITY_PAY";

    /**
     * app支付
     *
     * @return
     */
    @Override
    @SneakyThrows
    public JSONObject appPay(PayOrderModel payOrderModel) {
        try {
            AlipayTradeAppPayModel model = new AlipayTradeAppPayModel();
            model.setSubject(payOrderModel.getBody());
            model.setOutTradeNo(payOrderModel.getOutTradeNo());
            model.setTimeoutExpress(payOrderModel.getTimeoutExpress());
            BigDecimal totalAmount = payOrderModel.getTradeAmt().divide(new BigDecimal(100)).setScale(2);
            model.setTotalAmount(totalAmount.toString());
            model.setPassbackParams(payOrderModel.getExt());
            model.setProductCode(PRODUCT_CODE);
            AlipayTradeAppPayResponse response = aliPayApi.appPayToResponse(model, aliPayConfig.getNotifyUrl());
            String string = JSONObject.toJSONString(response);
            log.info("支付宝[app支付]返回结果：{}", string);
            JSONObject object = JSONObject.parseObject(string);
            if (!object.getBoolean("success")) {
                throw new ValidFailedException("下单失败");
            }
            String body = object.getString("body");
            log.info("获取支付宝下单返回结果：{}", body);
            JSONObject result = new JSONObject();
            result.put("packageParams", body);
            result.put("outTradeNo", payOrderModel.getOutTradeNo());
            return result;
        } catch (Exception e) {
            log.error("请求支付宝app下单异常", e);
            throw new ForbiddenException("请求支付宝app下单异常！");
        }
    }

    /**
     * 扫码支付
     *
     * @return
     */
    @Override
    @SneakyThrows
    public JSONObject scanCodePay(PayOrderModel payOrderModel) {
        try {
            AlipayTradePrecreateModel model = new AlipayTradePrecreateModel();
            model.setSubject(payOrderModel.getBody());
            //分->元
            BigDecimal totalAmount = payOrderModel.getTradeAmt().divide(new BigDecimal(100)).setScale(2);
            model.setTotalAmount(totalAmount.toString());
            model.setTimeoutExpress("3m");
            model.setOutTradeNo(payOrderModel.getOutTradeNo());
            AlipayTradePrecreateResponse response = aliPayApi.tradePrecreatePayToResponse(model, aliPayConfig.getNotifyUrl());
            log.info("支付宝[扫码支付]返回结果：{}", JSONObject.toJSONString(response));
            String code = response.getCode();
            String msg = response.getMsg();
            if (!"10000".equals(code)) {
                log.info("请求支付宝扫码下单失败：code:{},msg:{}", code, msg);
                throw new ValidFailedException(msg);
            }
            JSONObject jsonObject = JSONObject.parseObject(response.getBody());
            String qrCode = jsonObject.getJSONObject("alipay_trade_precreate_response").getString("qr_code");
            JSONObject result = new JSONObject();
            result.put("codeUrl", qrCode);
            result.put("outTradeNo", payOrderModel.getOutTradeNo());
            return result;
        } catch (Exception e) {
            log.error("请求支付宝扫码下单异常:{}", e);
            throw new ForbiddenException("请求支付宝扫码下单异常！");
        }
    }


}
