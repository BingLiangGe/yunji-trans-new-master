package cn.acheng1314.operator.task;

import cn.acheng1314.operator.entity.*;
import cn.acheng1314.operator.service.*;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 活动过期定时任务
 */
@Slf4j
@Component
public class ActivityScheduled {

    @Autowired
    private IActivityDetailInfoService activityDetailInfoService;

    @Autowired
    private IActivityDeviceTypeRelService activityDeviceTypeRelService;

    @Autowired
    private IActivityDeviceTagRelService activityDeviceTagRelService;

    @Autowired
    private ICouponResourceService couponResourceService;

    @Autowired
    private IDeviceResourceService deviceResourceService;

    /**
     * 每天晚上00:05执行
     */
    @Scheduled(cron = "0 5 0 * * ?")
    public void activityTask() {
        List<ActivityDetailInfo> detailInfoList = activityDetailInfoService.getExpireActivityList();
        if (CollectionUtils.isNotEmpty(detailInfoList)) {
            detailInfoList.stream().forEach(activityDetailInfo -> {
                activityDetailInfo.setIsExpire(Boolean.TRUE);
            });
            List<Long> activityIdList = detailInfoList.stream().map(ActivityDetailInfo::getId).collect(Collectors.toList());
            this.updateRel(activityIdList);
            //更新活动信息数据
            log.info("开始更新活动信息表");
            activityDetailInfoService.updateBatchById(detailInfoList);
        }
    }

    /**
     * 优惠劵task
     * 每天晚上00:03执行
     */
    @Scheduled(cron = "0 3 0 * * ?")
    private void couponTask() {
        List<CouponResource> couponResourceList = couponResourceService.getExpireCouponList();
        if (CollectionUtils.isNotEmpty(couponResourceList)) {
            couponResourceList.stream().forEach(couponResource -> {
                couponResource.setIsExpire(Boolean.TRUE);
            });
            List<Long> activityIdList = couponResourceList.stream().map(CouponResource::getActivityId).distinct().collect(Collectors.toList());
            this.updateRel(activityIdList);
            log.info("更新优惠劵");
            couponResourceService.updateBatchById(couponResourceList);
        }
    }

    /**
     * 设备资源task
     * 每天晚上00:02执行
     */
    @Scheduled(cron = "0 2 0 * * ?")
    private void deviceResourceTask() {
        List<DeviceResource> deviceResourceList = deviceResourceService.getExpireCouponList();
        if (CollectionUtils.isNotEmpty(deviceResourceList)) {
            deviceResourceList.stream().forEach(deviceResource -> {
                deviceResource.setIsExpire(Boolean.TRUE);
            });
            List<Long> activityIdList = deviceResourceList.stream().map(DeviceResource::getActivityId).distinct().collect(Collectors.toList());
            this.updateRel(activityIdList);
            log.info("更新设备资源");
            deviceResourceService.updateBatchById(deviceResourceList);
        }
    }


    /**
     * 更新关联表
     *
     * @param activityIdList
     */
    private void updateRel(List<Long> activityIdList) {
        List<ActivityDeviceTypeRel> deviceTypeRelList = activityDeviceTypeRelService.getDeviceTypeRelListByActivityIds(activityIdList);
        if (CollectionUtils.isNotEmpty(deviceTypeRelList)) {
            deviceTypeRelList.stream().forEach(activityDeviceTypeRel -> {
                activityDeviceTypeRel.setIsExpire(Boolean.TRUE);
            });
            log.info("开始更新设备类型关联表");
            activityDeviceTypeRelService.saveBatch(deviceTypeRelList);
        }
        List<ActivityDeviceTagRel> deviceTagRelList = activityDeviceTagRelService.getDeviceTagRelListByActivityIds(activityIdList);
        if (CollectionUtils.isNotEmpty(deviceTagRelList)) {
            deviceTagRelList.stream().forEach(activityDeviceTagRel -> {
                activityDeviceTagRel.setIsExpire(Boolean.TRUE);
            });
        }
        log.info("开始更新设备编号关联表");
        activityDeviceTagRelService.saveBatch(deviceTagRelList);
    }


}
