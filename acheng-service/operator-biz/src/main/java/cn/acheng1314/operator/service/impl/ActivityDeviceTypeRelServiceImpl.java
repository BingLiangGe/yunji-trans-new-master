package cn.acheng1314.operator.service.impl;

import cn.acheng1314.operator.entity.ActivityDeviceTypeRel;
import cn.acheng1314.operator.mapper.ActivityDeviceTypeRelMapper;
import cn.acheng1314.operator.service.IActivityDeviceTypeRelService;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(rollbackFor = Exception.class)
public class ActivityDeviceTypeRelServiceImpl extends ServiceImpl<ActivityDeviceTypeRelMapper, ActivityDeviceTypeRel> implements IActivityDeviceTypeRelService {

    @Override
    public List<ActivityDeviceTypeRel> getDeviceTypeRelListByActivityIds(List<Long> activityIds) {
        return this.list(Wrappers.<ActivityDeviceTypeRel>lambdaQuery()
                .eq(ActivityDeviceTypeRel::getIsExpire, Boolean.FALSE)
                .in(ActivityDeviceTypeRel::getActivityId, activityIds)
        );
    }

    /**
     * 根据设备类型id查询数据
     *
     * @param deviceTypeId
     * @return
     */
    @Override
    public List<ActivityDeviceTypeRel> getDeviceTypeRelByTypeId(Integer deviceTypeId) {
        return this.list(Wrappers.<ActivityDeviceTypeRel>lambdaQuery().eq(ActivityDeviceTypeRel::getDeviceTypeId, deviceTypeId));
    }

    @Override
    public List<ActivityDeviceTypeRel> getTypeRelListByDeviceTypeIds(List<Integer> deviceTypeIdList, Boolean deviceIsActivate, Boolean isExpire) {
        return this.list(Wrappers.<ActivityDeviceTypeRel>lambdaQuery()
                .eq(ActivityDeviceTypeRel::getDeviceIsActivate, deviceIsActivate)
                .eq(ActivityDeviceTypeRel::getIsExpire, isExpire)
                .in(ActivityDeviceTypeRel::getDeviceTypeId, deviceTypeIdList)
        );
    }

    @Override
    public List<ActivityDeviceTypeRel> getDeviceTypeRelByTypeIdAndUsed(Integer deviceTypeId, Boolean deviceIsActivate, Boolean isExpire) {
        return this.list(Wrappers.<ActivityDeviceTypeRel>lambdaQuery()
                .eq(ActivityDeviceTypeRel::getDeviceIsActivate, deviceIsActivate)
                .eq(ActivityDeviceTypeRel::getIsExpire, isExpire)
                .eq(ActivityDeviceTypeRel::getDeviceTypeId, deviceTypeId)
        );
    }
}
