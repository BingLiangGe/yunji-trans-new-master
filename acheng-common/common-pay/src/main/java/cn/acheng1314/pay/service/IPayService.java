package cn.acheng1314.pay.service;

import cn.acheng1314.pay.model.PayOrderModel;
import com.alibaba.fastjson.JSONObject;

/**
 * 支付接口
 */
public interface IPayService {

    /**
     * app支付
     *
     * @param payOrderModel
     * @return
     */
    JSONObject appPay(PayOrderModel payOrderModel);

    /**
     * 扫码支付
     *
     * @param payOrderModel
     * @return
     */
    JSONObject scanCodePay(PayOrderModel payOrderModel);

}
