package cn.acheng1314.operator.service;

import cn.acheng1314.operator.entity.DeviceResource;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

public interface IDeviceResourceService extends IService<DeviceResource> {
    DeviceResource getDeviceResourceByActivityId(Long activityId);

    List<DeviceResource> getDeviceResourceByActivityIdList(List<Long> activityIdList);

    List<DeviceResource> getExpireCouponList();
}
