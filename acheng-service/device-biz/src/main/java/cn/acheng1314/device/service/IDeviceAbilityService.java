package cn.acheng1314.device.service;

import cn.acheng1314.device.dto.DeviceServeOrAbilityPageDTO;
import cn.acheng1314.device.entity.DeviceAbility;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * 设备服务
 *
 * @author cheng
 */
public interface IDeviceAbilityService extends IService<DeviceAbility> {

    IPage<DeviceAbility> getDeviceServicePage(DeviceServeOrAbilityPageDTO dto);
}
