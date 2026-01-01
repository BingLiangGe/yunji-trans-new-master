package cn.acheng1314.device.pay;

import acheng1314.cn.exceptions.ValidFailedException;
import cn.acheng1314.operator.constant.DeviceResourcesEnum;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Component
public class BusinessPayTypeFactory {

    private final Map<DeviceResourcesEnum, BusinessPayTypeService> serviceMap = new HashMap<>();

    @Autowired
    private YunCoinPayComponent yunCoinPayComponent;

    @Autowired
    private VipPayComponent vipPayComponent;

    @PostConstruct
    public void init() {
        serviceMap.put(DeviceResourcesEnum.YUN_COIN, yunCoinPayComponent);
        serviceMap.put(DeviceResourcesEnum.VIP, vipPayComponent);
    }

    public BusinessPayTypeService route(DeviceResourcesEnum resourcesEnum) {
        return Optional.ofNullable(serviceMap.get(resourcesEnum)).orElseThrow(() -> new ValidFailedException("支付业务不存在"));
    }
}
