package cn.acheng1314.trans.service.impl;


import acheng1314.cn.util.Assert;
import cn.acheng1314.trans.entity.TransDeviceConfig;
import cn.acheng1314.trans.mapper.TransDeviceChannelConfigMapper;
import cn.acheng1314.trans.service.ITransDeviceConfigService;
import cn.acheng1314.wangyou.model.WYMobileAuthDevice;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

@Service
public class TransDeviceConfigServiceImpl extends ServiceImpl<TransDeviceChannelConfigMapper, TransDeviceConfig> implements ITransDeviceConfigService {

    @Override
    public WYMobileAuthDevice getConfigById(String deviceTag) {
        TransDeviceConfig config = getById(deviceTag);
        Assert.isNull(config, String.format("deviceTag：%s,未配置设备参数。", deviceTag));
        WYMobileAuthDevice authDevice = new WYMobileAuthDevice();
        authDevice.setAndroid(config.getAndroidApiVersion());
        authDevice.setAndroid_id(config.getAndroidId());
        authDevice.setAppName(config.getAppName());
        authDevice.setAppPackage(config.getAppPackage());
        authDevice.setAppVer(config.getAppVersion());
        authDevice.setImei(config.getImei());
        authDevice.setSn(deviceTag);
        authDevice.setHeight(config.getScreenHeight());
        authDevice.setWidth(config.getScreenWidth());
        return authDevice;

    }
}
