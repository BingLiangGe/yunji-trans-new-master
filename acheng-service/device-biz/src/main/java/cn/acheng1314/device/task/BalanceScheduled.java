package cn.acheng1314.device.task;

import cn.acheng1314.device.entity.DeviceSkydriveBalance;
import cn.acheng1314.device.entity.DeviceVoiceBalance;
import cn.acheng1314.device.service.IDeviceSkydriveBalanceService;
import cn.acheng1314.device.service.IDeviceVoiceBalanceService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 余量过期定时任务
 */
@Slf4j
@Component
public class BalanceScheduled {

    @Autowired
    private IDeviceVoiceBalanceService deviceVoiceBalanceService;

    @Autowired
    private IDeviceSkydriveBalanceService deviceSkydriveBalanceService;

    /**
     * 00:01执行
     */
    @Scheduled(cron = "0 1 0 * * ?")
    public void task() {
        LocalDateTime now = LocalDateTime.now();
        List<DeviceVoiceBalance> voiceBalanceList = deviceVoiceBalanceService.queryBalancesByTime(now);
        if (CollectionUtils.isNotEmpty(voiceBalanceList)) {
            voiceBalanceList.stream().forEach(voiceBalance -> {
                voiceBalance.setIsExpire(Boolean.TRUE);
            });
            log.info("开始更新语音包余额数据过期状态");
            deviceVoiceBalanceService.updateBatchById(voiceBalanceList);
        }
        List<DeviceSkydriveBalance> skydriveBalanceList = deviceSkydriveBalanceService.queryBalancesByTime(now);
        if (CollectionUtils.isNotEmpty(skydriveBalanceList)) {
            skydriveBalanceList.stream().forEach(skydiveBalance -> {
                skydiveBalance.setIsExpire(Boolean.TRUE);
            });
            log.info("开始更新网盘余额数据过期状态");
            deviceSkydriveBalanceService.updateBatchById(skydriveBalanceList);
        }
    }


}
