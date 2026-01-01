package cn.acheng1314.operator.service.impl;

import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.operator.entity.ActivityDetailInfo;
import cn.acheng1314.operator.entity.CouponResource;
import cn.acheng1314.operator.mapper.CouponResourceMapper;
import cn.acheng1314.operator.service.IActivityDetailInfoService;
import cn.acheng1314.operator.service.ICouponResourceService;
import cn.acheng1314.operator.vo.CouponDetailVO;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional(rollbackFor = Exception.class)
public class CouponResourceServiceImpl extends ServiceImpl<CouponResourceMapper, CouponResource> implements ICouponResourceService {

    @Autowired
    private IActivityDetailInfoService activityDetailInfoService;

    @Override
    public ResponseWrap<List<CouponDetailVO>> getCouponListByIds(List<Long> couponIds) {
        List<CouponResource> list = this.list(Wrappers.<CouponResource>lambdaQuery()
                .in(CouponResource::getId, couponIds)
                .orderByDesc(CouponResource::getCreateTime)
        );
        if (CollectionUtils.isEmpty(list)) {
            return ResponseWrap.<List<CouponDetailVO>>instance().ok(null, "查询成功！");
        }
        List<CouponDetailVO> voList = this.getCouponDetailVO(list, null);
        return ResponseWrap.<List<CouponDetailVO>>instance().ok(voList, "查询成功！");
    }

    @Override
    public ResponseWrap<List<CouponDetailVO>> getCouponListByIdsAndType(List<Long> couponIds, String couponType) {
        List<CouponResource> list = this.list(Wrappers.<CouponResource>lambdaQuery()
                .in(CouponResource::getId, couponIds)
                .orderByDesc(CouponResource::getCreateTime)
        );
        if (CollectionUtils.isEmpty(list)) {
            return ResponseWrap.<List<CouponDetailVO>>instance().ok(null, "查询成功！");
        }
        List<CouponDetailVO> voList = getCouponDetailVO(list, couponType);
        return ResponseWrap.<List<CouponDetailVO>>instance().ok(voList, "查询成功！");
    }

    @Override
    public CouponResource getCouponByActivityId(Long activityId) {
        return this.getOne(Wrappers.<CouponResource>lambdaQuery()
                .eq(CouponResource::getActivityId, activityId)
        );
    }

    @Override
    public List<CouponResource> getCouponByActivityIdList(List<Long> activityIdList) {
        return this.list(Wrappers.<CouponResource>lambdaQuery()
                .in(CouponResource::getActivityId, activityIdList)
        );
    }

    @Override
    public List<CouponResource> getExpireCouponList() {
        return this.list(Wrappers.<CouponResource>lambdaQuery()
                .eq(CouponResource::getIsExpire, Boolean.FALSE)
                .le(CouponResource::getEndTime, LocalDateTime.now())
        );
    }

    /**
     * 获取详细信息
     *
     * @param list
     * @return
     */
    private List<CouponDetailVO> getCouponDetailVO(List<CouponResource> list, String couponType) {
        List<Long> activityIds = list.stream().map(CouponResource::getActivityId).distinct().collect(Collectors.toList());
        List<ActivityDetailInfo> infoList = activityDetailInfoService.getActivityByIds(activityIds);
        Map<Long, ActivityDetailInfo> detailInfoMap = new HashMap<>();
        if (!CollectionUtils.isEmpty(infoList)) {
            detailInfoMap = infoList.stream().collect(Collectors.toMap(ActivityDetailInfo::getId, detailInfo -> detailInfo));
        }
        Map<Long, ActivityDetailInfo> finalDetailInfoMap = detailInfoMap;
        List<CouponDetailVO> voList = new ArrayList<>();
        list.stream().forEach(couponResource -> {
            String resourcesTypes = couponResource.getResourcesTypes();
            List<String> resourcesTypeList = Arrays.asList(resourcesTypes.split(";"));
            for (String resourceType : resourcesTypeList) {
                if (StringUtils.isNotBlank(couponType)) {
                    if (!resourceType.equals(couponType)) {
                        continue;
                    }
                }
                CouponDetailVO vo = new CouponDetailVO();
                BeanUtils.copyProperties(couponResource, vo);
                vo.setCouponId(couponResource.getId());
                ActivityDetailInfo detailInfo = finalDetailInfoMap.get(couponResource.getActivityId());
                if (null != detailInfo) {
                    vo.setStatus(detailInfo.getStatus());
                }
                vo.setResourcesType(resourceType);
                voList.add(vo);
            }
        });
        return voList;
    }
}
