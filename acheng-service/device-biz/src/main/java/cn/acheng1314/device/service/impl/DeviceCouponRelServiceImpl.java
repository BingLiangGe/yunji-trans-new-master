package cn.acheng1314.device.service.impl;

import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.device.dto.DeviceCouponRelModel;
import cn.acheng1314.device.entity.Device;
import cn.acheng1314.device.entity.DeviceCouponRel;
import cn.acheng1314.device.mapper.DeviceCouponRelMapper;
import cn.acheng1314.device.service.IDeviceCouponRelService;
import cn.acheng1314.operator.constant.ActivityTypeEnum;
import cn.acheng1314.operator.constant.ExpireTypeEnum;
import cn.acheng1314.operator.dto.GetActivityByRegionOrTypeDTO;
import cn.acheng1314.operator.feign.RemoteActivityApi;
import cn.acheng1314.operator.vo.ResourceDetailVO;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
@Transactional(rollbackFor = Exception.class)
public class DeviceCouponRelServiceImpl extends ServiceImpl<DeviceCouponRelMapper, DeviceCouponRel> implements IDeviceCouponRelService {

    @Autowired
    private RemoteActivityApi remoteActivityApi;

    /**
     * 批量添加关联信息
     *
     * @param modelList
     * @return
     */
    @Override
    public ResponseWrap<Void> addBatchRel(List<DeviceCouponRelModel> modelList) {
        List<DeviceCouponRel> couponRelList = modelList.stream().map(model -> {
            DeviceCouponRel rel = new DeviceCouponRel();
            BeanUtils.copyProperties(model, rel);
            return rel;
        }).collect(Collectors.toList());
        boolean batch = this.saveBatch(couponRelList);
        if (!batch) {
            return ResponseWrap.<Void>instance().initHttpCode(HttpStatus.BAD_REQUEST, "添加失败！");
        }
        return ResponseWrap.<Void>instance().initHttpCode(HttpStatus.OK, "添加成功！");
    }

    /**
     * 根据设备tag查询关联信息
     *
     * @param deviceTag
     * @return
     */
    @Override
    public List<DeviceCouponRel> queryRelByTag(String deviceTag) {
        return this.list(Wrappers.<DeviceCouponRel>lambdaQuery()
                .eq(DeviceCouponRel::getDeviceTag, deviceTag)
                .eq(DeviceCouponRel::getIsUsed, Boolean.FALSE)
                .eq(DeviceCouponRel::getIsExpire, Boolean.FALSE)
        );
    }

    /**
     * 校验优惠劵信息
     *
     * @param couponIdList
     * @param resourceType
     * @return
     */
    @Override
    public boolean checkCoupon(List<Long> couponIdList, String resourceType, String deviceTag) {
        List<DeviceCouponRel> list = this.list(Wrappers.<DeviceCouponRel>lambdaQuery()
                .eq(DeviceCouponRel::getDeviceTag, deviceTag)
                .eq(DeviceCouponRel::getCouponType, resourceType)
                .eq(DeviceCouponRel::getIsUsed, Boolean.FALSE)
                .eq(DeviceCouponRel::getIsExpire, Boolean.FALSE)
                .in(DeviceCouponRel::getCouponId, couponIdList)
        );
        if (CollectionUtils.isEmpty(list)) {
            return false;
        }
        Map<Long, DeviceCouponRel> deviceCouponRelMap = list.stream()
                .collect(Collectors.toMap(DeviceCouponRel::getCouponId, deviceCouponRel -> deviceCouponRel));
        for (Long couponId : couponIdList) {
            if (null == deviceCouponRelMap.get(couponId)) {
                return false;
            }
        }
        return true;
    }

    /**
     * 修改优惠劵使用状态
     *
     * @param couponIdList
     * @param deviceTag
     * @param isUsed
     */
    @SneakyThrows
    @Override
    public boolean updateRelUsedByIds(List<Long> couponIdList, String deviceTag, Boolean isUsed, LocalDateTime usedTime, String couponType) {
        return this.update(Wrappers.<DeviceCouponRel>lambdaUpdate()
                .eq(DeviceCouponRel::getDeviceTag, deviceTag)
                .eq(DeviceCouponRel::getCouponType, couponType)
                .set(DeviceCouponRel::getIsUsed, isUsed)
                .set(DeviceCouponRel::getUsedTime, usedTime)
                .in(DeviceCouponRel::getCouponId, couponIdList)
        );
    }

    /**
     * 根据优惠劵类型和id查询关联信息
     *
     * @param couponType
     * @param couponId
     * @return
     */
    @Override
    public DeviceCouponRel queryByTypeAndCouponId(String couponType, Long couponId, String deviceTag) {
        return this.getOne(Wrappers.<DeviceCouponRel>lambdaUpdate()
                .eq(DeviceCouponRel::getDeviceTag, deviceTag)
                .eq(DeviceCouponRel::getCouponType, couponType)
                .eq(DeviceCouponRel::getCouponId, couponId)
        );
    }

    /**
     * 添加激活后优惠劵
     *
     * @param device
     */
    @Override
    public void addActiveCouponRel(Device device) {
        GetActivityByRegionOrTypeDTO dto = new GetActivityByRegionOrTypeDTO();
        dto.setDeviceIsActivate(Boolean.TRUE);
        dto.setRegionId(device.getRegionId());
        dto.setDeviceTypeId(device.getDeviceTypeId());
        dto.setActivityType(ActivityTypeEnum.COUPON.getCode());
        dto.setDeviceTag(device.getTag());
        ResponseWrap<List<ResourceDetailVO>> responseWrap = remoteActivityApi.getActivityByRegionOrType(dto);
        if (HttpStatus.OK.value() != responseWrap.getCode()) {
            log.info("查询优惠劵信息失败！");
            return;
        }
        List<ResourceDetailVO> detailVOList = responseWrap.getData();
        if (CollectionUtils.isNotEmpty(detailVOList)) {
            List<Long> couponIdList = detailVOList.stream().map(ResourceDetailVO::getResourceId).distinct().collect(Collectors.toList());
            List<DeviceCouponRel> couponRelList = this.list(Wrappers.<DeviceCouponRel>lambdaQuery().in(DeviceCouponRel::getCouponId, couponIdList));
            if (CollectionUtils.isNotEmpty(couponRelList)) {
                List<Long> collect = couponRelList.stream().map(DeviceCouponRel::getCouponId).collect(Collectors.toList());
                detailVOList.removeIf(detailVO -> collect.contains(detailVO.getResourceId()));
            }
            if (CollectionUtils.isNotEmpty(detailVOList)) {
                List<DeviceCouponRel> relList = new ArrayList<>();
                detailVOList.stream().forEach(detailVO -> {
                    LocalDateTime beginTime = detailVO.getBeginTime();
                    LocalDateTime endTime = detailVO.getEndTime();
                    String expireType = detailVO.getExpireType();
                    if (ExpireTypeEnum.EXPIRE_DATE.getCode().equals(expireType)) {
                        beginTime = LocalDateTime.now().toLocalDate().atStartOfDay();
                        Integer days = Integer.valueOf(detailVO.getExpireTimeStr());
                        endTime = LocalDateTime.now().plusDays(days);
                    }
                    DeviceCouponRel rel = new DeviceCouponRel();
                    rel.setIsUsed(Boolean.FALSE);
                    rel.setDeviceTag(device.getTag());
                    rel.setCouponId(detailVO.getResourceId());
                    rel.setCouponType(detailVO.getResourceType());
                    rel.setIsExpire(Boolean.FALSE);
                    rel.setBeginTime(beginTime);
                    rel.setEndTime(endTime);
                    relList.add(rel);
                });
                this.saveBatch(relList);
            }
        }
    }

    @Override
    public List<DeviceCouponRel> queryExpireList() {
        return this.list(Wrappers.<DeviceCouponRel>lambdaQuery()
                .eq(DeviceCouponRel::getIsExpire, Boolean.FALSE)
                .le(DeviceCouponRel::getEndTime, LocalDateTime.now())
        );
    }

    @Override
    public List<DeviceCouponRel> queryRelByTagAndCouponType(String deviceTag, String resourcesType) {
        return this.list(Wrappers.<DeviceCouponRel>lambdaQuery()
                .eq(DeviceCouponRel::getDeviceTag, deviceTag)
                .eq(StringUtils.isNotBlank(resourcesType), DeviceCouponRel::getCouponType, resourcesType)
                .eq(DeviceCouponRel::getIsUsed, Boolean.FALSE)
                .eq(DeviceCouponRel::getIsExpire, Boolean.FALSE)
        );
    }

}
