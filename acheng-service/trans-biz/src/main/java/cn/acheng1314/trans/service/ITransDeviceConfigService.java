package cn.acheng1314.trans.service;


import cn.acheng1314.trans.entity.TransDeviceConfig;
import cn.acheng1314.wangyou.model.WYMobileAuthDevice;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * 移动设备与翻译通道对应的进件配置参数服务
 */
public interface ITransDeviceConfigService extends IService<TransDeviceConfig> {

    WYMobileAuthDevice getConfigById(String deviceTag);
}
