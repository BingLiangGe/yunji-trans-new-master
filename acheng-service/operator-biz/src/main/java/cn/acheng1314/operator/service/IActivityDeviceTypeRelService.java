package cn.acheng1314.operator.service;

import cn.acheng1314.operator.entity.ActivityDeviceTypeRel;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

public interface IActivityDeviceTypeRelService extends IService<ActivityDeviceTypeRel> {
    List<ActivityDeviceTypeRel> getDeviceTypeRelListByActivityIds(List<Long> activityIds);

    List<ActivityDeviceTypeRel> getDeviceTypeRelByTypeId(Integer deviceTypeId);

    List<ActivityDeviceTypeRel> getTypeRelListByDeviceTypeIds(List<Integer> asList,  Boolean deviceIsActivate, Boolean isExpire);

    List<ActivityDeviceTypeRel> getDeviceTypeRelByTypeIdAndUsed(Integer deviceTypeId, Boolean deviceIsActivate, Boolean isExpire);
}
