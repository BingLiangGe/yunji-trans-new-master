package cn.acheng1314.device.task;

import cn.acheng1314.device.constant.PayStatusEnum;
import cn.acheng1314.device.entity.PayInfo;
import cn.acheng1314.device.entity.SkydriveBuyInfo;
import cn.acheng1314.device.entity.VoiceBuyInfo;
import cn.acheng1314.device.service.IDeviceCouponRelService;
import cn.acheng1314.device.service.IPayInfoService;
import cn.acheng1314.device.service.ISkydriveBuyInfoService;
import cn.acheng1314.device.service.IVoiceBuyInfoService;
import cn.acheng1314.operator.constant.DeviceResourcesEnum;
import com.alibaba.fastjson.JSONArray;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 取消订单任务
 */
@Component
@Slf4j
public class CancelOrderScheduled {

    @Autowired
    private IPayInfoService payInfoService;

    @Autowired
    private IVoiceBuyInfoService voiceBuyInfoService;

    @Autowired
    private ISkydriveBuyInfoService skydriveBuyInfoService;

    @Autowired
    private IDeviceCouponRelService deviceCouponRelService;

    /**
     * 每三分钟执行一次
     */
    @Scheduled(cron = "0 */3 * * * ?")
    private void task() {
        LocalDateTime plusMinutes = LocalDateTime.now().minusDays(1);
        List<PayInfo> payInfoList = payInfoService.list(Wrappers.<PayInfo>lambdaQuery()
                .eq(PayInfo::getPayStatus, PayStatusEnum.PAY_ING.getCode())
                .le(PayInfo::getCreateTime, plusMinutes)
        );
        if (CollectionUtils.isNotEmpty(payInfoList)) {
            log.info("取消订单任务--订单不为空！");
            Map<String, List<PayInfo>> listMap = payInfoList.stream()
                    .collect(Collectors.groupingBy(PayInfo::getPayType));
            List<PayInfo> voicePayInfoList = listMap.get(DeviceResourcesEnum.VOICE.getCode());
            if (CollectionUtils.isNotEmpty(voicePayInfoList)) {
                //语音包
                List<Long> payOrderIdList = voicePayInfoList.stream().map(PayInfo::getId).collect(Collectors.toList());
                Map<String, List<Long>> tagCouponIdMap = this.getVoiceBuyInfo(payOrderIdList);
                if (tagCouponIdMap.size() > 0) {
                    for (Map.Entry<String, List<Long>> entry : tagCouponIdMap.entrySet()) {
                        deviceCouponRelService.updateRelUsedByIds(entry.getValue(), entry.getKey(), Boolean.FALSE, null, DeviceResourcesEnum.VOICE.getCode());
                    }
                }
                voicePayInfoList.stream().forEach(payInfo -> {
                    payInfo.setPayStatus(PayStatusEnum.PAY_FAIL.getCode());
                });
                payInfoService.updateBatchById(voicePayInfoList);
            }
            //本地网盘
//            this.updateSkydrivePayInfo(listMap.get(DeviceResourcesEnum.LOCAL.getCode()), DeviceResourcesEnum.LOCAL.getCode());
            //国际网盘
//            this.updateSkydrivePayInfo(listMap.get(DeviceResourcesEnum.INTER.getCode()), DeviceResourcesEnum.INTER.getCode());
        }
    }

    private void updateSkydrivePayInfo(List<PayInfo> skydrivePayInfoList, String skydriveType) {
        if (CollectionUtils.isNotEmpty(skydrivePayInfoList)) {
            List<Long> payOrderIdList = skydrivePayInfoList.stream().map(PayInfo::getId).collect(Collectors.toList());
            Map<String, List<Long>> tagCouponIdMap = this.getSkydriveBuyInfo(payOrderIdList, skydriveType);
            if (tagCouponIdMap.size() > 0) {
                for (Map.Entry<String, List<Long>> entry : tagCouponIdMap.entrySet()) {
                    deviceCouponRelService.updateRelUsedByIds(entry.getValue(), entry.getKey(), Boolean.FALSE, null, skydriveType);
                }
            }
            skydrivePayInfoList.stream().forEach(payInfo -> {
                payInfo.setPayStatus(PayStatusEnum.PAY_FAIL.getCode());
            });
            payInfoService.updateBatchById(skydrivePayInfoList);
        }
    }


    /**
     * 获取语音包购买记录
     *
     * @param payOrderIdList
     * @return
     */
    private Map<String, List<Long>> getVoiceBuyInfo(List<Long> payOrderIdList) {
        List<VoiceBuyInfo> voiceBuyInfoList = voiceBuyInfoService.list(Wrappers.<VoiceBuyInfo>lambdaQuery()
                .isNotNull(VoiceBuyInfo::getActivityIds)
                .in(VoiceBuyInfo::getPayOrderId, payOrderIdList)
        );
        Map<String, List<Long>> tagCouponIdMap = new HashMap<>();
        if (CollectionUtils.isNotEmpty(voiceBuyInfoList)) {
            Map<String, List<VoiceBuyInfo>> tagListMap = voiceBuyInfoList.stream().collect(Collectors.groupingBy(VoiceBuyInfo::getDeviceTag));
            for (Map.Entry<String, List<VoiceBuyInfo>> entry : tagListMap.entrySet()) {
                List<String> collect = entry.getValue().stream().map(VoiceBuyInfo::getActivityIds).collect(Collectors.toList());
                List<Long> couponIdLongList = new ArrayList<>();
                for (String couponIds : collect) {
                    List couponIdList = JSONArray.parseObject(couponIds, List.class);
                    for (Object couponId : couponIdList) {
                        couponIdLongList.add(Long.valueOf(couponId.toString()));
                    }
                }
                couponIdLongList = couponIdLongList.stream().distinct().collect(Collectors.toList());
                tagCouponIdMap.put(entry.getKey(), couponIdLongList);
            }
        }
        return tagCouponIdMap;
    }

    /**
     * 获取网盘购买记录
     *
     * @param payOrderIdList
     * @return
     */
    private Map<String, List<Long>> getSkydriveBuyInfo(List<Long> payOrderIdList, String skydriveType) {
        List<SkydriveBuyInfo> skydriveBuyInfoList = skydriveBuyInfoService.list(Wrappers.<SkydriveBuyInfo>lambdaQuery()
                .eq(SkydriveBuyInfo::getType, skydriveType)
                .isNotNull(SkydriveBuyInfo::getActivityIds)
                .in(SkydriveBuyInfo::getPayOrderId, payOrderIdList)
        );
        Map<String, List<Long>> tagCouponIdMap = new HashMap<>();
        if (CollectionUtils.isNotEmpty(skydriveBuyInfoList)) {
            Map<String, List<SkydriveBuyInfo>> tagListMap = skydriveBuyInfoList.stream().collect(Collectors.groupingBy(SkydriveBuyInfo::getDeviceTag));
            for (Map.Entry<String, List<SkydriveBuyInfo>> entry : tagListMap.entrySet()) {
                List<String> collect = entry.getValue().stream().map(SkydriveBuyInfo::getActivityIds).collect(Collectors.toList());
                List<Long> couponIdLongList = new ArrayList<>();
                for (String couponIds : collect) {
                    List couponIdList = JSONArray.parseObject(couponIds, List.class);
                    for (Object couponId : couponIdList) {
                        couponIdLongList.add(Long.valueOf(couponId.toString()));
                    }
                }
                couponIdLongList = couponIdLongList.stream().distinct().collect(Collectors.toList());
                tagCouponIdMap.put(entry.getKey(), couponIdLongList);
            }
        }
        return tagCouponIdMap;
    }
}
