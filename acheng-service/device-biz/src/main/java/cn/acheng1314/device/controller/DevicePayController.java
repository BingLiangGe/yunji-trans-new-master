package cn.acheng1314.device.controller;

import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.pay.callback.PayCallBackUtil;
import cn.acheng1314.pay.model.AliPayCallBackParams;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;

/**
 * @Title: 支付回调
 * @Author: X-TAN
 * @Date: 2020/6/17 18:07
 */
@Slf4j
@RestController("device")
public class DevicePayController {

    /**
     * 购买语音包或者网盘包
     *
     * @return
     */
    @PostMapping("pay")
    public ResponseWrap<Boolean> pay() {
        return null;
    }


    @PostMapping("alipay/callBack")
    public String callBack(HttpServletRequest request) {
        log.info("支付宝回调参数信息：{}", JSON.toJSONString(request.getParameterMap()));

        //转换支付宝参数
        AliPayCallBackParams callBackParams = PayCallBackUtil.aliPayCallBackParams(request);

        //如果订单成功
        if (AliPayCallBackParams.AliPayStatusEnum.TRADE_FINISHED.equals(callBackParams.getStatus())
                || AliPayCallBackParams.AliPayStatusEnum.TRADE_SUCCESS.equals(callBackParams.getStatus())) {
            if ("".equals(callBackParams.getExt())) {

            }
        }
        return PayCallBackUtil.ALIPAY_CALLBACK_RETURN;
    }
}
