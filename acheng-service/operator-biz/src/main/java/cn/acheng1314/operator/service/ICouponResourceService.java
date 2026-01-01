package cn.acheng1314.operator.service;

import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.operator.entity.CouponResource;
import cn.acheng1314.operator.vo.CouponDetailVO;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

public interface ICouponResourceService extends IService<CouponResource> {
    ResponseWrap<List<CouponDetailVO>> getCouponListByIds(List<Long> couponIds);

    ResponseWrap<List<CouponDetailVO>> getCouponListByIdsAndType(List<Long> couponIds, String couponType);

    CouponResource getCouponByActivityId(Long activityId);

    List<CouponResource> getCouponByActivityIdList(List<Long> activityIdList);

    List<CouponResource> getExpireCouponList();
}
