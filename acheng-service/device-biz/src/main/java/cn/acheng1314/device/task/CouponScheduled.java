package cn.acheng1314.device.task;

import cn.acheng1314.device.entity.DeviceCouponRel;
import cn.acheng1314.device.service.IDeviceCouponRelService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 优惠劵定时任务
 */
@Component
@Slf4j
public class CouponScheduled {

    @Autowired
    private IDeviceCouponRelService deviceCouponRelService;

    /**
     * 每天00:03执行
     */
    @Scheduled(cron = "0 3 0 * * ?")
    public void updateExpireTask() {
        List<DeviceCouponRel> deviceCouponRelList = deviceCouponRelService.queryExpireList();
        if (CollectionUtils.isNotEmpty(deviceCouponRelList)) {
            log.info("优惠劵关联信息不为空");
            deviceCouponRelList.stream().forEach(deviceCouponRel -> {
                deviceCouponRel.setIsExpire(Boolean.TRUE);
            });
            deviceCouponRelService.updateBatchById(deviceCouponRelList);
        }
    }

}
