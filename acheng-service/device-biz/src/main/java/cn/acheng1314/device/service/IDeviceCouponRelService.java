package cn.acheng1314.device.service;

import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.device.dto.DeviceCouponRelModel;
import cn.acheng1314.device.entity.Device;
import cn.acheng1314.device.entity.DeviceCouponRel;
import com.baomidou.mybatisplus.extension.service.IService;

import java.time.LocalDateTime;
import java.util.List;

public interface IDeviceCouponRelService extends IService<DeviceCouponRel> {
    ResponseWrap<Void> addBatchRel(List<DeviceCouponRelModel> modelList);

    List<DeviceCouponRel> queryRelByTag(String deviceTag);

    boolean checkCoupon(List<Long> couponIdList, String resourceType, String deviceTag);

    boolean updateRelUsedByIds(List<Long> couponIdList, String deviceTag, Boolean isUsed, LocalDateTime usedTime,String couponType);

    DeviceCouponRel queryByTypeAndCouponId(String resourceType, Long couponId,String deviceTag);

    void addActiveCouponRel(Device device);

    List<DeviceCouponRel> queryExpireList();

    List<DeviceCouponRel> queryRelByTagAndCouponType(String deviceTag, String resourcesType);
}
