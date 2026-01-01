package cn.acheng1314.operator.service;

import cn.acheng1314.operator.entity.ActivityDeviceTagRel;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

public interface IActivityDeviceTagRelService extends IService<ActivityDeviceTagRel> {
    List<ActivityDeviceTagRel> getDeviceTagRelListByActivityIds(List<Long> activityIds);

    List<ActivityDeviceTagRel> getDeviceTagRelByTag(String deviceTag);

    List<ActivityDeviceTagRel> getDeviceTagRelByTypeIdAndUsed(String deviceTag, Boolean isExpire);
}
