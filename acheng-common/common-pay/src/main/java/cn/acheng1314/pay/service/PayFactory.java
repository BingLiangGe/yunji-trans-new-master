package cn.acheng1314.pay.service;

import acheng1314.cn.exceptions.NotFoundException;
import cn.acheng1314.pay.constant.PayChannelEnum;
import cn.acheng1314.pay.service.impl.AliIPayService;
import cn.acheng1314.pay.service.impl.PaypalServiceI;
import cn.acheng1314.pay.service.impl.WxIPayService;
import lombok.SneakyThrows;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class PayFactory {

    @Autowired
    private AliIPayService aliPayService;

    @Autowired
    private WxIPayService wxPayService;

    @Autowired
    private PaypalServiceI paypalService;

    private Map<PayChannelEnum, IPayService> map = new ConcurrentHashMap<>();

    @PostConstruct
    public void init() {
        map.put(PayChannelEnum.WEIXIN, wxPayService);
        map.put(PayChannelEnum.ALIPAY, aliPayService);
        map.put(PayChannelEnum.PAYPAL, paypalService);
    }

    @SneakyThrows
    public IPayService getPayServiceRoute(PayChannelEnum channelEnum) {
        IPayService IPayService = map.get(channelEnum);
        if (null == IPayService) {
            throw new NotFoundException("未找到对应支付路由！");
        }
        return IPayService;
    }

}
