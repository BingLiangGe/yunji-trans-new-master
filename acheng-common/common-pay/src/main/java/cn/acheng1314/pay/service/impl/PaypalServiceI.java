package cn.acheng1314.pay.service.impl;

import cn.acheng1314.pay.model.PayOrderModel;
import cn.acheng1314.pay.service.IPayService;
import com.alibaba.fastjson.JSONObject;
import org.springframework.stereotype.Component;

/**
 * paypal海外支付
 */
@Component
public class PaypalServiceI implements IPayService {

    @Override
    public JSONObject appPay(PayOrderModel payOrderModel) {
        return null;
    }

    @Override
    public JSONObject scanCodePay(PayOrderModel payOrderModel) {
        return null;
    }
}
