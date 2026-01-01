package cn.acheng1314.operator.service.impl;

import acheng1314.cn.exceptions.ForbiddenException;
import acheng1314.cn.exceptions.NotFoundException;
import acheng1314.cn.exceptions.ValidFailedException;
import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.device.dto.AddBatchCouponRelDTO;
import cn.acheng1314.device.dto.DeviceCouponRelModel;
import cn.acheng1314.device.dto.GetDeviceByRegionAndTypeDTO;
import cn.acheng1314.device.entity.Device;
import cn.acheng1314.device.entity.DeviceType;
import cn.acheng1314.device.feign.RemoteDeviceApi;
import cn.acheng1314.device.feign.RemoteDeviceTypeApi;
import cn.acheng1314.operator.constant.ActivityTypeEnum;
import cn.acheng1314.operator.constant.ExpireTypeEnum;
import cn.acheng1314.operator.dto.*;
import cn.acheng1314.operator.entity.*;
import cn.acheng1314.operator.mapper.ActivityDetailInfoMapper;
import cn.acheng1314.operator.service.*;
import cn.acheng1314.operator.vo.ActivityDetaiInfoVO;
import cn.acheng1314.operator.vo.ActivityDetailInfoRegionVO;
import cn.acheng1314.operator.vo.EditStatusVO;
import cn.acheng1314.operator.vo.ResourceDetailVO;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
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

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Transactional(rollbackFor = Exception.class)
@Service
@Slf4j
public class ActivityDetailInfoServiceImpl extends ServiceImpl<ActivityDetailInfoMapper, ActivityDetailInfo> implements IActivityDetailInfoService {

    @Autowired
    private IDeviceResourceService deviceResourceService;
    @Autowired
    private ICouponResourceService couponResourceService;
    @Autowired
    private IActivityDeviceTagRelService activityDeviceTagRelService;
    @Autowired
    private IActivityDeviceTypeRelService activityDeviceTypeRelService;
    @Autowired
    private RemoteDeviceApi remoteDeviceApi;
    @Autowired
    private RemoteDeviceTypeApi remoteDeviceTypeApi;

    /**
     * 添加活动
     *
     * @param dto
     * @return
     */
    @SneakyThrows
    @Override
    public ResponseWrap<ActivityDetailInfo> addActivity(AddActivityDetailDTO dto) {
        try {
            List<ActivityDetailInfo> list = this.list(Wrappers.<ActivityDetailInfo>lambdaQuery().eq(ActivityDetailInfo::getName, dto.getName()));
            if (!CollectionUtils.isEmpty(list)) {
                return ResponseWrap.<ActivityDetailInfo>instance().initHttpCode(HttpStatus.BAD_REQUEST, "活动名称不能相同！");
            }
            ResponseWrap responseWrap = this.checkActivity(dto);
            if (null != responseWrap) {
                return responseWrap;
            }
            ActivityDetailInfo detailInfo = new ActivityDetailInfo();
            BeanUtils.copyProperties(dto, detailInfo);
            if (ExpireTypeEnum.SPECIFY_TIME.getCode().equals(dto.getExpireType())) {
                String[] split = dto.getExpireTimeStr().split("-");
                detailInfo.setBeginTime(getLocalDateTime(split[0], "yyyy.MM.dd"));
                detailInfo.setEndTime(getLocalDateTime(split[1], "yyyy.MM.dd"));
            }
            this.save(detailInfo);
            //判断设备资源和优惠劵
            Long resourceId;
            LocalDateTime endTime;
            LocalDateTime beginTime;
            if (ActivityTypeEnum.RESOURCES.getCode().equals(dto.getActivityType())) {
                //设备资源信息
                DeviceResource resource = this.saveDeviceResource(detailInfo.getId(), dto.getDeviceResourcesModel());
                resourceId = resource.getId();
                beginTime = resource.getBeginTime();
                endTime = resource.getEndTime();
            } else {
                //优惠劵资源信息
                CouponResource couponResource = this.saveCouponResouce(detailInfo.getId(), dto.getCouponResourcesModel());
                resourceId = couponResource.getId();
                beginTime = couponResource.getBeginTime();
                endTime = couponResource.getEndTime();
            }
            Boolean deviceIsActivate = dto.getDeviceIsActivate();
            //添加区域，设备类型，设备编号信息
            this.saveDeviceTagRel(detailInfo.getId(), dto.getDeviceTags());
            this.saveDeviceTypeRel(detailInfo.getId(), dto.getDeviceTypeIds(), deviceIsActivate);
            if (dto.getDeviceIsActivate() && ActivityTypeEnum.COUPON.getCode().equals(dto.getActivityType())) {
                log.info("开始保存设备优惠劵关联信息");
                this.saveDeviceCouponRel(dto, resourceId, beginTime, endTime);
            }
            return ResponseWrap.<ActivityDetailInfo>instance().wrap(detailInfo, "添加活动成功！");
        } catch (Exception e) {
            log.error("添加活动异常:{}", e);
            throw new ForbiddenException("添加活动异常！");
        }
    }

    /**
     * 校验活动
     *
     * @param dto
     */
    private ResponseWrap checkActivity(AddActivityDetailDTO dto) {
        if (!dto.getDeviceIsActivate()) {
            List<ActivityDetailInfoRegionVO> detailInfoList = baseMapper.selectInfoByRegionIdAndTypeIds(dto.getRegionId(), dto.getDeviceTypeIds());
            if (CollectionUtils.isNotEmpty(detailInfoList)) {
                //类型id，list：resourcesType
                Map<Integer, List<String>> deviceTypeResoureMap = new HashMap<>();
                List<Long> activityIdList = detailInfoList.stream().map(ActivityDetailInfoRegionVO::getId).collect(Collectors.toList());
                Map<Integer, List<ActivityDetailInfoRegionVO>> deviceTypeIdMap = detailInfoList.stream()
                        .collect(Collectors.groupingBy(ActivityDetailInfoRegionVO::getDeviceTypeId));
                List<DeviceResource> deviceResourceList = deviceResourceService.getDeviceResourceByActivityIdList(activityIdList);
                if (CollectionUtils.isNotEmpty(deviceResourceList)) {
                    Map<Long, DeviceResource> activityDeviceResourceMap = deviceResourceList.stream()
                            .collect(Collectors.toMap(DeviceResource::getActivityId, deviceResource -> deviceResource));
                    for (Map.Entry<Integer, List<ActivityDetailInfoRegionVO>> entry : deviceTypeIdMap.entrySet()) {
                        Integer deviceTypeId = entry.getKey();
                        List<String> resourceTypeList = new ArrayList<>();
                        List<ActivityDetailInfoRegionVO> value = entry.getValue();
                        value.stream().forEach(regionVO -> {
                            DeviceResource deviceResource = activityDeviceResourceMap.get(regionVO.getId());
                            if (null != deviceResource) {
                                String resourcesType = deviceResource.getResourcesType();
                                resourceTypeList.add(resourcesType);
                            }
                        });
                        List<String> collect = resourceTypeList.stream().distinct().collect(Collectors.toList());
                        if (CollectionUtils.isNotEmpty(deviceTypeResoureMap.get(deviceTypeId))) {
                            List<String> deviceTypeIds = deviceTypeResoureMap.get(deviceTypeId);
                            deviceTypeIds.addAll(collect);
                            List<String> newCollect = deviceTypeIds.stream().distinct().collect(Collectors.toList());
                            deviceTypeResoureMap.put(deviceTypeId, newCollect);
                        } else {
                            deviceTypeResoureMap.put(deviceTypeId, collect);
                        }
                    }
                }
                List<CouponResource> couponByActivityIdList = couponResourceService.getCouponByActivityIdList(activityIdList);
                if (CollectionUtils.isNotEmpty(couponByActivityIdList)) {
                    Map<Long, CouponResource> activityCouponMap = couponByActivityIdList.stream()
                            .collect(Collectors.toMap(CouponResource::getActivityId, couponResource -> couponResource));
                    for (Map.Entry<Integer, List<ActivityDetailInfoRegionVO>> entry : deviceTypeIdMap.entrySet()) {
                        Integer deviceTypeId = entry.getKey();
                        List<String> resourceTypeList = new ArrayList<>();
                        List<ActivityDetailInfoRegionVO> value = entry.getValue();
                        value.stream().forEach(regionVO -> {
                            CouponResource couponResource = activityCouponMap.get(regionVO.getId());
                            if (null != couponResource) {
                                String resourcesType = couponResource.getResourcesTypes();
                                List<String> resourceTypes = Arrays.asList(resourcesType.split(";"));
                                resourceTypeList.addAll(resourceTypes);
                            }
                        });
                        List<String> collect = resourceTypeList.stream().distinct().collect(Collectors.toList());
                        if (CollectionUtils.isNotEmpty(deviceTypeResoureMap.get(deviceTypeId))) {
                            List<String> deviceTypeIds = deviceTypeResoureMap.get(deviceTypeId);
                            deviceTypeIds.addAll(collect);
                            List<String> newCollect = deviceTypeIds.stream().distinct().collect(Collectors.toList());
                            deviceTypeResoureMap.put(deviceTypeId, newCollect);
                        } else {
                            deviceTypeResoureMap.put(deviceTypeId, collect);
                        }
                    }
                }
                List<Integer> deviceTypeIds = Arrays.asList(dto.getDeviceTypeIds());
                if (ActivityTypeEnum.RESOURCES.getCode().equals(dto.getActivityType())) {
                    String resourcesType = dto.getDeviceResourcesModel().getResourcesType();
                    for (Integer deviceTypeId : deviceTypeIds) {
                        List<String> resourceTypeList = deviceTypeResoureMap.get(deviceTypeId);
                        if (CollectionUtils.isNotEmpty(resourceTypeList)) {
                            if (resourceTypeList.contains(resourcesType)) {
                                ResponseWrap<DeviceType> responseWrap = remoteDeviceTypeApi.getTypeByTypeId(deviceTypeId);
                                if (HttpStatus.OK.value() != responseWrap.getCode()) {
                                    return ResponseWrap.<ActivityDetailInfo>instance().initHttpCode(HttpStatus.BAD_REQUEST, "查询设备类型信息失败！");
                                }
                                DeviceType deviceType = responseWrap.getData();
                                return ResponseWrap.<ActivityDetailInfo>instance().initHttpCode(HttpStatus.BAD_REQUEST, "该渠道下的设备类型[" + deviceType.getName() + "]已添加其他活动，不能重复添加！");
                            }
                        }
                    }
                } else {
                    String resourcesType = dto.getCouponResourcesModel().getResourcesTypes();
                    List<String> resourceTypes = Arrays.asList(resourcesType.split(";"));
                    for (Integer deviceTypeId : deviceTypeIds) {
                        List<String> resourceTypeList = deviceTypeResoureMap.get(deviceTypeId);
                        if (CollectionUtils.isNotEmpty(resourceTypeList)) {
                            List<String> collect = resourceTypeList.stream()
                                    .filter(item -> resourceTypes.contains(item)).collect(Collectors.toList());
                            if (CollectionUtils.isNotEmpty(collect)) {
                                ResponseWrap<DeviceType> responseWrap = remoteDeviceTypeApi.getTypeByTypeId(deviceTypeId);
                                if (HttpStatus.OK.value() != responseWrap.getCode()) {
                                    return ResponseWrap.<ActivityDetailInfo>instance().initHttpCode(HttpStatus.BAD_REQUEST, "查询设备类型信息失败！");
                                }
                                DeviceType deviceType = responseWrap.getData();
                                return ResponseWrap.<ActivityDetailInfo>instance().initHttpCode(HttpStatus.BAD_REQUEST, "该渠道下的设备类型[" + deviceType.getName() + "]已添加其他活动，不能重复添加！");
                            }
                        }
                    }
                }
            }
        }
        return null;
    }

    /**
     * 保存设备优惠劵关联数据
     */
    @SneakyThrows
    private void saveDeviceCouponRel(AddActivityDetailDTO dto, Long resourceId, LocalDateTime beginTime, LocalDateTime endTime) {
        //开始查询相关联的设备
        String[] deviceTags = dto.getDeviceTags();
        Integer[] deviceTypeIds = dto.getDeviceTypeIds();
        Integer regionId = dto.getRegionId();
        List<String> deviceTagList = new ArrayList<>();
        if (null != deviceTags && deviceTags.length > 0) {
            deviceTagList = Arrays.asList(deviceTags);
        } else {
            List<Integer> deviceTypeIdList = new ArrayList<>();
            if (null != deviceTypeIds && deviceTypeIds.length > 0) {
                deviceTypeIdList = Arrays.asList(deviceTypeIds);
            }
            GetDeviceByRegionAndTypeDTO regionAndTypeDTO = new GetDeviceByRegionAndTypeDTO();
            regionAndTypeDTO.setRegionId(regionId);
            regionAndTypeDTO.setDeviceTypeIds(deviceTypeIdList);
            ResponseWrap<List<Device>> deviceListResp = remoteDeviceApi.getDeviceByRegionIdAndType(regionAndTypeDTO);
            if (HttpStatus.OK.value() != deviceListResp.getCode().intValue()) {
                throw new NotFoundException("设备信息查询有误！");
            }
            List<Device> deviceList = deviceListResp.getData();
            if (!CollectionUtils.isEmpty(deviceList)) {
                deviceTagList = deviceList.stream().map(Device::getTag).collect(Collectors.toList());
            }
        }
        CouponResourcesModel couponResourcesModel = dto.getCouponResourcesModel();
        String resourcesTypes = couponResourcesModel.getResourcesTypes();
        String expireType = couponResourcesModel.getExpireType();
        if (ExpireTypeEnum.EXPIRE_DATE.getCode().equals(expireType)) {
            beginTime = LocalDateTime.now().toLocalDate().atStartOfDay();
            Integer days = Integer.valueOf(couponResourcesModel.getExpireTimeStr());
            endTime = LocalDateTime.now().plusDays(days);
        }
        List<String> resourceTypeList = Arrays.asList(resourcesTypes.split(";"));
        if (!CollectionUtils.isEmpty(deviceTagList)) {
            List<DeviceCouponRelModel> collect = new ArrayList<>();
            LocalDateTime finalBeginTime = beginTime;
            LocalDateTime finalEndTime = endTime;
            deviceTagList.stream().forEach(deviceTag -> {
                for (String couponType : resourceTypeList) {
                    DeviceCouponRelModel model = new DeviceCouponRelModel();
                    model.setCouponId(resourceId);
                    model.setBeginTime(finalBeginTime);
                    model.setEndTime(finalEndTime);
                    model.setCouponType(couponType);
                    model.setDeviceTag(deviceTag);
                    collect.add(model);
                }
            });
            AddBatchCouponRelDTO relDTO = new AddBatchCouponRelDTO();
            relDTO.setModelList(collect);
            ResponseWrap<Void> responseWrap = remoteDeviceApi.addBatchCouponRel(relDTO);
            if (HttpStatus.OK.value() != responseWrap.getCode().intValue()) {
                throw new ValidFailedException("发放优惠劵失败！");
            }
        }
    }


    /**
     * 分页查询活动信息
     *
     * @param dto
     * @return
     */
    @Override
    public ResponseWrap<PageVo<ActivityDetaiInfoVO>> findPage(ActivityDetailPageDTO dto) {
        IPage<ActivityDetailInfo> page = this.page(new Page<>(dto.getPageNum(), dto.getPageSize()),
                Wrappers.<ActivityDetailInfo>lambdaQuery()
                        .eq(ActivityDetailInfo::getDeviceIsActivate, dto.getDeviceIsActivate())
                        .eq(StringUtils.isNotBlank(dto.getActivityType()), ActivityDetailInfo::getActivityType, dto.getActivityType())
                        .eq(null != dto.getStatus(), ActivityDetailInfo::getStatus, dto.getStatus())
                        .ge(null != dto.getBeginTime(), ActivityDetailInfo::getCreateTime, dto.getBeginTime())
                        .lt(null != dto.getEndTime(), ActivityDetailInfo::getCreateTime, dto.getEndTime())
                        .orderByDesc(ActivityDetailInfo::getCreateTime)
        );
        List<ActivityDetailInfo> records = page.getRecords();
        IPage<ActivityDetaiInfoVO> result = new Page<>(dto.getPageNum(), dto.getPageSize());
        if (CollectionUtils.isEmpty(records)) {
            return ResponseWrap.<ActivityDetaiInfoVO>instance().coverToPage(result, "分页查询成功！");
        }
        List<ActivityDetaiInfoVO> voList = this.getDetailList(records);
        result.setTotal(page.getTotal());
        result.setRecords(voList);
        return ResponseWrap.<ActivityDetaiInfoVO>instance().coverToPage(result, "分页查询成功！");
    }

    /**
     * 根据活动id查询活动信息列表
     *
     * @param detailIds
     * @return
     */
    @Override
    public ResponseWrap<List<ActivityDetaiInfoVO>> getDetailListByIds(List<Long> detailIds) {
        List<ActivityDetailInfo> activityDetailInfos = this.list(Wrappers.<ActivityDetailInfo>lambdaQuery().in(ActivityDetailInfo::getId, detailIds));
        if (CollectionUtils.isEmpty(activityDetailInfos)) {
            return ResponseWrap.<List<ActivityDetaiInfoVO>>instance().wrap(new ArrayList<ActivityDetaiInfoVO>(), "查询成功！");
        }
        List<ActivityDetaiInfoVO> voList = this.getDetailList(activityDetailInfos);
        return ResponseWrap.<List<ActivityDetaiInfoVO>>instance().wrap(voList, "查询成功！");
    }

    /**
     * 启用/禁用状态
     *
     * @param dto
     * @return
     */
    @Override
    public ResponseWrap<Void> editStatus(EditStatusVO dto) {
        ActivityDetailInfo detailInfo = this.getById(dto.getActivityId());
        if (null == detailInfo) {
            return ResponseWrap.<Void>instance().initHttpCode(HttpStatus.BAD_REQUEST, "活动信息不存在！");
        }
        detailInfo.setStatus(dto.getStatus());
        this.updateById(detailInfo);
        return ResponseWrap.<Void>instance().initHttpCode(HttpStatus.OK, "修改成功！");
    }

    /**
     * 根据设备信息查询信息列表
     *
     * @param dto
     * @return
     */
    @Override
    public ResponseWrap<List<ActivityDetaiInfoVO>> getActivityByDeviceInfo(GetActivityByDeviceInfoDTO dto) {
        boolean deviceIsActivate = dto.getDeviceIsActivate();
        List<Long> activityIdList = new ArrayList<>();
        if (deviceIsActivate) {
            //已激活设备
            List<ActivityDeviceTagRel> deviceTagRelList = activityDeviceTagRelService.getDeviceTagRelByTag(dto.getDeviceTag());
            if (!CollectionUtils.isEmpty(deviceTagRelList)) {
                List<Long> collect = deviceTagRelList.stream()
                        .map(ActivityDeviceTagRel::getActivityId).distinct().collect(Collectors.toList());
                if (!CollectionUtils.isEmpty(collect)) {
                    activityIdList.addAll(collect);
                }
            }
        }
        List<ActivityDeviceTypeRel> deviceTypeRelList = activityDeviceTypeRelService.getDeviceTypeRelByTypeId(dto.getDeviceTypeId());
        if (!CollectionUtils.isEmpty(deviceTypeRelList)) {
            List<Long> collect = deviceTypeRelList.stream()
                    .map(ActivityDeviceTypeRel::getActivityId).distinct().collect(Collectors.toList());
            if (!CollectionUtils.isEmpty(collect)) {
                activityIdList.addAll(collect);
            }
        }
        List<Long> distinctActivityIdList = activityIdList.stream().distinct().collect(Collectors.toList());
        //查询活动信息
        List<ActivityDetailInfo> list = this.list(Wrappers.<ActivityDetailInfo>lambdaQuery()
                .eq(ActivityDetailInfo::getDeviceIsActivate, dto.getDeviceIsActivate())
                .eq(ActivityDetailInfo::getStatus, Boolean.TRUE)
                .in(ActivityDetailInfo::getId, distinctActivityIdList)
        );
        List<ActivityDetaiInfoVO> voList = this.getInfoVoList(list);
        return ResponseWrap.<List<ActivityDetaiInfoVO>>instance().ok(voList, "查询成功！");
    }

    @Override
    public List<ActivityDetailInfo> getActivityByIds(List<Long> activityIds) {
        return this.list(Wrappers.<ActivityDetailInfo>lambdaQuery().in(ActivityDetailInfo::getId, activityIds));
    }

    /**
     * 根据设备类型或区域信息查询活动信息
     *
     * @param dto
     * @return
     */
    @Override
    public ResponseWrap<List<ResourceDetailVO>> getActivityByRegionOrType(GetActivityByRegionOrTypeDTO dto) {
        List<ActivityDetailInfo> detailInfoList = new ArrayList<>();
        List<ActivityDeviceTypeRel> activityDeviceTypeRelList = activityDeviceTypeRelService.getDeviceTypeRelByTypeIdAndUsed(dto.getDeviceTypeId(),
                dto.getDeviceIsActivate(), Boolean.FALSE);
        if (dto.getDeviceIsActivate()) {
            List<ActivityDeviceTagRel> activityDeviceTagRelList = activityDeviceTagRelService.getDeviceTagRelByTypeIdAndUsed(dto.getDeviceTag(), Boolean.FALSE);
            if (CollectionUtils.isEmpty(activityDeviceTypeRelList) && CollectionUtils.isEmpty(activityDeviceTagRelList)) {
                return ResponseWrap.<List<ResourceDetailVO>>instance().ok(new ArrayList<>(), "查询成功！");
            }
            if (CollectionUtils.isNotEmpty(activityDeviceTypeRelList)) {
                List<Long> activityIds = activityDeviceTypeRelList.stream().map(ActivityDeviceTypeRel::getActivityId)
                        .distinct().collect(Collectors.toList());
                detailInfoList = this.list(Wrappers.<ActivityDetailInfo>lambdaQuery()
                        .eq(ActivityDetailInfo::getRegionId, dto.getRegionId())
                        .eq(ActivityDetailInfo::getStatus, Boolean.TRUE)
                        .eq(StringUtils.isNotBlank(dto.getActivityType()), ActivityDetailInfo::getActivityType, dto.getActivityType())
                        .in(ActivityDetailInfo::getId, activityIds)
                );
            }
            if (CollectionUtils.isNotEmpty(activityDeviceTagRelList)) {
                List<Long> activityIds = activityDeviceTagRelList.stream()
                        .map(ActivityDeviceTagRel::getActivityId)
                        .distinct().collect(Collectors.toList());
                List<ActivityDetailInfo> detailInfos = this.list(Wrappers.<ActivityDetailInfo>lambdaQuery()
                        .eq(ActivityDetailInfo::getStatus, Boolean.TRUE)
                        .eq(StringUtils.isNotBlank(dto.getActivityType()), ActivityDetailInfo::getActivityType, dto.getActivityType())
                        .in(ActivityDetailInfo::getId, activityIds)
                );
                if (CollectionUtils.isNotEmpty(detailInfos)) {
                    if (CollectionUtils.isNotEmpty(detailInfoList)) {
                        detailInfoList.addAll(detailInfos);
                        detailInfoList = detailInfoList.stream().distinct().collect(Collectors.toList());
                    }
                }
            }
        } else {
            if (CollectionUtils.isEmpty(activityDeviceTypeRelList)) {
                return ResponseWrap.<List<ResourceDetailVO>>instance().ok(new ArrayList<>(), "查询成功！");
            }
            List<Long> activityIds = activityDeviceTypeRelList.stream()
                    .map(ActivityDeviceTypeRel::getActivityId)
                    .distinct().collect(Collectors.toList());
            detailInfoList = this.list(Wrappers.<ActivityDetailInfo>lambdaQuery()
                    .eq(ActivityDetailInfo::getRegionId, dto.getRegionId())
                    .eq(ActivityDetailInfo::getStatus, Boolean.TRUE)
                    .eq(StringUtils.isNotBlank(dto.getActivityType()), ActivityDetailInfo::getActivityType, dto.getActivityType())
                    .in(ActivityDetailInfo::getId, activityIds)
            );
        }
        if (CollectionUtils.isEmpty(detailInfoList)) {
            return ResponseWrap.<List<ResourceDetailVO>>instance().ok(new ArrayList<>(), "查询成功！");
        }
        Map<String, List<ActivityDetailInfo>> listMap = detailInfoList.stream().collect(Collectors.groupingBy(ActivityDetailInfo::getActivityType));
        //优惠劵列表
        List<ActivityDetailInfo> couponList = listMap.get(ActivityTypeEnum.COUPON.getCode());
        Map<Long, CouponResource> couponResourceMap = new HashMap<>();
        if (CollectionUtils.isNotEmpty(couponList)) {
            List<Long> activityIdList = couponList.stream().map(ActivityDetailInfo::getId).distinct().collect(Collectors.toList());
            List<CouponResource> couponResourceList = couponResourceService.getCouponByActivityIdList(activityIdList);
            if (CollectionUtils.isNotEmpty(couponResourceList)) {
                couponResourceMap = couponResourceList.stream().collect(Collectors.toMap(CouponResource::getActivityId, couponResource -> couponResource));
            }
        }
        //设备资源列表
        List<ActivityDetailInfo> resourcesList = listMap.get(ActivityTypeEnum.RESOURCES.getCode());
        Map<Long, DeviceResource> deviceResourceMap = new HashMap<>();
        if (CollectionUtils.isNotEmpty(resourcesList)) {
            List<Long> activityIdList = resourcesList.stream().map(ActivityDetailInfo::getId).distinct().collect(Collectors.toList());
            List<DeviceResource> deviceResourceList = deviceResourceService.getDeviceResourceByActivityIdList(activityIdList);
            if (CollectionUtils.isNotEmpty(deviceResourceList)) {
                deviceResourceMap = deviceResourceList.stream().collect(Collectors.toMap(DeviceResource::getActivityId, deviceResource -> deviceResource));
            }
        }
        List<ResourceDetailVO> resourceDetailVOList = this.getResourceDetailVOList(detailInfoList, couponResourceMap, deviceResourceMap);
        return ResponseWrap.<List<ResourceDetailVO>>instance().ok(resourceDetailVOList, "查询成功！");
    }

    /**
     * 获取资源数据
     *
     * @param detailInfoList    活动数据
     * @param couponResourceMap 优惠劵信息
     * @param deviceResourceMap 设备资源信息
     * @return
     */
    private List<ResourceDetailVO> getResourceDetailVOList(List<ActivityDetailInfo> detailInfoList,
                                                           Map<Long, CouponResource> couponResourceMap,
                                                           Map<Long, DeviceResource> deviceResourceMap) {
        List<ResourceDetailVO> resourceDetailVOList = new ArrayList<>();
        detailInfoList.stream().forEach(activityDetailInfo -> {
            if (ActivityTypeEnum.COUPON.getCode().equals(activityDetailInfo.getActivityType())) {
                //优惠劵信息
                CouponResource couponResource = couponResourceMap.get(activityDetailInfo.getId());
                if (null != couponResource) {
                    String resourcesTypes = couponResource.getResourcesTypes();
                    String[] split = resourcesTypes.split(";");
                    for (String resourceType : split) {
                        ResourceDetailVO detailVO = new ResourceDetailVO();
                        BeanUtils.copyProperties(couponResource, detailVO);
                        detailVO.setResourceType(resourceType);
                        detailVO.setResourceId(couponResource.getId());
                        detailVO.setActivityType(activityDetailInfo.getActivityType());
                        resourceDetailVOList.add(detailVO);
                    }
                }
            } else {
                //设备资源信息
                DeviceResource deviceResource = deviceResourceMap.get(activityDetailInfo.getId());
                if (null != deviceResource) {
                    String resourcesTypes = deviceResource.getResourcesType();
                    String[] split = resourcesTypes.split(";");
                    for (String resourceType : split) {
                        ResourceDetailVO detailVO = new ResourceDetailVO();
                        BeanUtils.copyProperties(deviceResource, detailVO);
                        detailVO.setResourceType(resourceType);
                        detailVO.setResourceId(deviceResource.getId());
                        detailVO.setActivityType(activityDetailInfo.getActivityType());
                        resourceDetailVOList.add(detailVO);
                    }
                }
            }
        });
        return resourceDetailVOList;
    }


    /**
     * 查询过期活动
     *
     * @return
     */
    @Override
    public List<ActivityDetailInfo> getExpireActivityList() {
        return this.list(Wrappers.<ActivityDetailInfo>lambdaQuery()
                .eq(ActivityDetailInfo::getIsExpire, Boolean.FALSE)
                .le(ActivityDetailInfo::getEndTime, LocalDateTime.now())
        );
    }

    /**
     * 获取详细信息列表
     *
     * @param records
     * @return
     */
    private List<ActivityDetaiInfoVO> getDetailList(List<ActivityDetailInfo> records) {
        List<ActivityDetaiInfoVO> voList = this.getInfoVoList(records);
        //活动id列表
        List<Long> activityIds = records.stream().map(ActivityDetailInfo::getId).distinct().collect(Collectors.toList());
        Map<Long, String[]> deviceTagsMap = this.getDeviceTags(activityIds);
        Map<Long, Integer[]> deviceTypeIdsMap = this.getDeviceTypeIds(activityIds);
        voList.stream().forEach(vo -> {
            vo.setDeviceTags(deviceTagsMap.get(vo.getId()));
            vo.setDeviceTypeIds(deviceTypeIdsMap.get(vo.getId()));
        });
        return voList;
    }

    /**
     * 获取详细信息返回包装类
     *
     * @param records
     * @return
     */
    private List<ActivityDetaiInfoVO> getInfoVoList(List<ActivityDetailInfo> records) {
        //活动id列表
        List<Long> activityIds = records.stream().map(ActivityDetailInfo::getId).distinct().collect(Collectors.toList());
        Map<Long, DeviceResource> deviceResourceMap = new HashMap<>();
        //查询设备资源表
        List<DeviceResource> deviceResourceList = deviceResourceService.list(Wrappers.<DeviceResource>lambdaQuery()
                .in(DeviceResource::getActivityId, activityIds));
        if (!CollectionUtils.isEmpty(deviceResourceList)) {
            deviceResourceMap = deviceResourceList.stream().collect(Collectors.toMap(DeviceResource::getActivityId, deviceResource -> deviceResource));
        }
        Map<Long, CouponResource> couponResourceMap = new HashMap<>();
        //查询优惠劵资源表
        List<CouponResource> couponResourceList = couponResourceService.list(Wrappers.<CouponResource>lambdaQuery()
                .in(CouponResource::getActivityId, activityIds));
        if (!CollectionUtils.isEmpty(couponResourceList)) {
            couponResourceMap = couponResourceList.stream().collect(Collectors.toMap(CouponResource::getActivityId, couponResource -> couponResource));
        }
        Map<Long, DeviceResource> finalDeviceResourceMap = deviceResourceMap;
        Map<Long, CouponResource> finalCouponResourceMap = couponResourceMap;
        List<ActivityDetaiInfoVO> voList = records.stream().map(detailInfo -> {
            ActivityDetaiInfoVO vo = new ActivityDetaiInfoVO();
            BeanUtils.copyProperties(detailInfo, vo);
            if (ActivityTypeEnum.RESOURCES.getCode().equals(detailInfo.getActivityType())
                    && finalDeviceResourceMap.size() > 0) {
                vo.setDeviceResourcesModel(finalDeviceResourceMap.get(detailInfo.getId()));
            }

            if (ActivityTypeEnum.COUPON.getCode().equals(detailInfo.getActivityType())
                    && finalCouponResourceMap.size() > 0) {
                vo.setCouponResourcesModel(finalCouponResourceMap.get(detailInfo.getId()));
            }
            return vo;
        }).collect(Collectors.toList());
        return voList;
    }


    /**
     * 获取设备编号
     */
    private Map<Long, String[]> getDeviceTags(List<Long> activityIds) {
        List<ActivityDeviceTagRel> deviceTagRels = activityDeviceTagRelService.getDeviceTagRelListByActivityIds(activityIds);
        Map<Long, String[]> activityIdTagMap = new HashMap<>();
        if (!CollectionUtils.isEmpty(deviceTagRels)) {
            Map<Long, List<ActivityDeviceTagRel>> listMap = deviceTagRels.stream().collect(Collectors.groupingBy(ActivityDeviceTagRel::getActivityId));
            for (Map.Entry<Long, List<ActivityDeviceTagRel>> entry : listMap.entrySet()) {
                Long activityId = entry.getKey();
                List<ActivityDeviceTagRel> deviceTagList = entry.getValue();
                List<String> tagList = deviceTagList.stream().map(deviceTagRel -> deviceTagRel.getDeviceTag()).distinct().collect(Collectors.toList());
                activityIdTagMap.put(activityId, tagList.toArray(new String[tagList.size()]));
            }
        }
        return activityIdTagMap;
    }

    /**
     * 获取设备类型ids
     */
    private Map<Long, Integer[]> getDeviceTypeIds(List<Long> activityIds) {
        List<ActivityDeviceTypeRel> deviceTypeRels = activityDeviceTypeRelService.getDeviceTypeRelListByActivityIds(activityIds);
        Map<Long, Integer[]> activityIdTypeMap = new HashMap<>();
        if (!CollectionUtils.isEmpty(deviceTypeRels)) {
            Map<Long, List<ActivityDeviceTypeRel>> listMap = deviceTypeRels.stream().collect(Collectors.groupingBy(ActivityDeviceTypeRel::getActivityId));
            for (Map.Entry<Long, List<ActivityDeviceTypeRel>> entry : listMap.entrySet()) {
                Long activityId = entry.getKey();
                List<ActivityDeviceTypeRel> deviceTypeList = entry.getValue();
                List<Integer> idList = deviceTypeList.stream().map(activityDeviceTypeRel -> activityDeviceTypeRel.getDeviceTypeId()).distinct().collect(Collectors.toList());
                activityIdTypeMap.put(activityId, idList.toArray(new Integer[idList.size()]));
            }
        }
        return activityIdTypeMap;
    }

    /**
     * 保存设备资源
     */
    private DeviceResource saveDeviceResource(Long activityId, DeviceResourcesModel deviceModel) {
        DeviceResource resource = new DeviceResource();
        BeanUtils.copyProperties(deviceModel, resource);
        resource.setActivityId(activityId);
        if (ExpireTypeEnum.SPECIFY_TIME.getCode().equals(deviceModel.getExpireType())) {
            String[] split = deviceModel.getExpireTimeStr().split("-");
            resource.setBeginTime(getLocalDateTime(split[0], "yyyy.MM.dd"));
            resource.setEndTime(getLocalDateTime(split[1], "yyyy.MM.dd"));
        }
        deviceResourceService.save(resource);
        return resource;
    }

    /**
     * 保存优惠劵信息
     */
    private CouponResource saveCouponResouce(Long activityId, CouponResourcesModel couponModel) {
        CouponResource resource = new CouponResource();
        BeanUtils.copyProperties(couponModel, resource);
        resource.setActivityId(activityId);
        if (ExpireTypeEnum.SPECIFY_TIME.getCode().equals(couponModel.getExpireType())) {
            String[] split = couponModel.getExpireTimeStr().split("-");
            resource.setBeginTime(getLocalDateTime(split[0], "yyyy.MM.dd"));
            resource.setEndTime(getLocalDateTime(split[1], "yyyy.MM.dd"));
        }
        couponResourceService.save(resource);
        return resource;
    }

    /**
     * 保存活动类型关联表信息
     */
    private void saveDeviceTypeRel(Long activityId, Integer[] deviceTypeIds, Boolean deviceIsActivate) {
        if (null != deviceTypeIds && deviceTypeIds.length > 0) {
            List<ActivityDeviceTypeRel> collect = Arrays.asList(deviceTypeIds).stream().map(str -> {
                ActivityDeviceTypeRel deviceTypeRel = new ActivityDeviceTypeRel();
                deviceTypeRel.setActivityId(activityId);
                deviceTypeRel.setDeviceTypeId(Integer.valueOf(str));
                deviceTypeRel.setDeviceIsActivate(deviceIsActivate);
                deviceTypeRel.setIsExpire(Boolean.FALSE);
                return deviceTypeRel;
            }).collect(Collectors.toList());
            if (deviceTypeIds.length > 1) {
                //批量保存
                activityDeviceTypeRelService.saveBatch(collect);
            } else {
                //单个保存
                activityDeviceTypeRelService.save(collect.get(0));
            }
        }
    }

    /**
     * 保存活动设备编号关联表信息
     */
    private void saveDeviceTagRel(Long activityId, String[] deviceTags) {
        if (null != deviceTags && deviceTags.length > 0) {
            List<ActivityDeviceTagRel> collect = Arrays.asList(deviceTags).stream().map(str -> {
                ActivityDeviceTagRel deviceTagRel = new ActivityDeviceTagRel();
                deviceTagRel.setActivityId(activityId);
                deviceTagRel.setDeviceTag(str);
                deviceTagRel.setIsExpire(Boolean.FALSE);
                return deviceTagRel;
            }).collect(Collectors.toList());
            if (deviceTags.length > 1) {
                //批量保存
                activityDeviceTagRelService.saveBatch(collect);
            } else {
                //单个保存
                activityDeviceTagRelService.save(collect.get(0));
            }
        }

    }

    /**
     * 获取时间
     *
     * @param timeStr    时间字符串
     * @param patternStr 时间格式
     * @return
     */
    private LocalDateTime getLocalDateTime(String timeStr, String patternStr) {
        return LocalDate.parse(timeStr, DateTimeFormatter.ofPattern(patternStr)).atStartOfDay();
    }

}
