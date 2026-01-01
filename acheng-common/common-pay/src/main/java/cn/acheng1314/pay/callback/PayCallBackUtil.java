package cn.acheng1314.pay.callback;

import cn.acheng1314.pay.model.AliPayCallBackParams;

import javax.servlet.http.HttpServletRequest;
import java.math.BigDecimal;

/**
 * @Title: 支付回调参数转换
 * @Author: X-TAN
 * @Date: 2020/6/17 21:10
 */
public class PayCallBackUtil {

    /**
     * 支付宝回调返回参数
     */
    public static String ALIPAY_CALLBACK_RETURN = "success";

    /**
     * @param request 支付宝回调参数
     * @return
     */
    public static AliPayCallBackParams aliPayCallBackParams(HttpServletRequest request) {
        return AliPayCallBackParams.builder()
                .tradeNo(request.getParameter("trade_no"))
                .outTradeNo(request.getParameter("out_trade_no"))
                .amount(new BigDecimal(request.getParameter("total_amount")))
                .buyerId(request.getParameter("buyer_id"))
                .ext(request.getParameter("ext"))
                .status(AliPayCallBackParams.AliPayStatusEnum.getStatus(request.getParameter("trade_status")))
                .build();
    }
}
