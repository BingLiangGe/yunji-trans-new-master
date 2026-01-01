package cn.acheng1314.operator.service.impl;

import cn.acheng1314.operator.entity.ActivityDeviceTagRel;
import cn.acheng1314.operator.mapper.ActivityDeviceTagRelMapper;
import cn.acheng1314.operator.service.IActivityDeviceTagRelService;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(rollbackFor = Exception.class)
public class ActivityDeviceTagRelServiceImpl extends ServiceImpl<ActivityDeviceTagRelMapper, ActivityDeviceTagRel> implements IActivityDeviceTagRelService {
    @Override
    public List<ActivityDeviceTagRel> getDeviceTagRelListByActivityIds(List<Long> activityIds) {
        return this.list(Wrappers.<ActivityDeviceTagRel>lambdaQuery()
                .eq(ActivityDeviceTagRel::getIsExpire, Boolean.FALSE)
                .in(ActivityDeviceTagRel::getActivityId, activityIds)
        );
    }

    /**
     * 根据设备编号查询信息
     *
     * @param deviceTag
     * @return
     */
    @Override
    public List<ActivityDeviceTagRel> getDeviceTagRelByTag(String deviceTag) {
        return this.list(Wrappers.<ActivityDeviceTagRel>lambdaQuery().eq(ActivityDeviceTagRel::getDeviceTag, deviceTag));
    }

    @Override
    public List<ActivityDeviceTagRel> getDeviceTagRelByTypeIdAndUsed(String deviceTag, Boolean isExpire) {
        return this.list(Wrappers.<ActivityDeviceTagRel>lambdaQuery()
                .eq(ActivityDeviceTagRel::getDeviceTag, deviceTag)
                .eq(ActivityDeviceTagRel::getIsExpire, isExpire)
        );
    }
}
