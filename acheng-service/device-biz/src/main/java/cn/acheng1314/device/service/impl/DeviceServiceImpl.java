package cn.acheng1314.device.service.impl;

import acheng1314.cn.exceptions.BusinessException;
import acheng1314.cn.exceptions.NotFoundException;
import acheng1314.cn.exceptions.ValidFailedException;
import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.device.config.DefaultRegion;
import cn.acheng1314.device.dto.*;
import cn.acheng1314.device.entity.*;
import cn.acheng1314.device.mapper.DeviceMapper;
import cn.acheng1314.device.service.*;
import cn.acheng1314.device.vo.*;
import cn.acheng1314.operator.dto.CouponIdsAndTypeDTO;
import cn.acheng1314.operator.dto.CouponIdsDTO;
import cn.acheng1314.operator.feign.RemoteActivityApi;
import cn.acheng1314.operator.vo.CouponDetailVO;
import cn.acheng1314.region.dto.GetProviderDTO;
import cn.acheng1314.region.dto.GetRegionDTO;
import cn.acheng1314.region.dto.RegionListDTO;
import cn.acheng1314.region.entity.Region;
import cn.acheng1314.region.feign.RemoteProviderApi;
import cn.acheng1314.region.feign.RemoteRegionApi;
import cn.acheng1314.region.vo.ProviderVO;
import com.alibaba.fastjson.JSONObject;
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

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service("deviceService")
@Slf4j
public class DeviceServiceImpl extends ServiceImpl<DeviceMapper, Device> implements IDeviceService {

    @Autowired
    private IDeviceTypeService deviceTypeService;

    @Autowired
    private RemoteRegionApi remoteRegionApi;

    @Autowired
    private RemoteProviderApi remoteProviderApi;

    @Autowired
    private RemoteActivityApi remoteActivityApi;

    @Autowired
    private IDeviceSkydriveBalanceService deviceSkydriveBalanceService;

    @Autowired
    private IDeviceVoiceBalanceService deviceVoiceBalanceService;

    @Autowired
    private IDeviceCouponRelService deviceCouponRelService;

    @Autowired
    private IActiveDeviceService activeDeviceService;

    @Autowired
    private DefaultRegion defaultRegion;

    @Override
    public Boolean putDevice(DeviceDTO dto) throws Exception {
        //获取设备类型信息
        DeviceType deviceType = deviceTypeService.getById(dto.getDeviceTypeId());
        if (null == deviceType) {
            throw new ValidFailedException("未找到该设备类型！请检查！");
        }

        //获取设备的渠道信息
        ResponseWrap<Region> regionWrap = remoteRegionApi.getRegion(new GetRegionDTO(dto.getRegionId()));
        if (HttpStatus.OK.value() != regionWrap.getCode()) {
            throw new ValidFailedException("渠道信息错误！请检查！");
        }

        Device device = JSONObject.parseObject(JSONObject.toJSONString(dto), Device.class);
        boolean isAutoActive = deviceType.getIsAutoActive() == Boolean.TRUE;
        device.setActiveStatus(isAutoActive);
        try {
            return save(device) && isAutoActive && activeDeviceService.save(
                    new ActiveDevice().setDeviceTag(device.getTag())
                            .setUserId(-1L).setCanUse(Boolean.TRUE)
                            .setRemark("云管家入库自动激活")
            );
        } catch (Exception e) {
            log.info("设备中心 -> 添加设备异常：", e);
            throw new ValidFailedException("该设备已入库！");
        }
    }

    @Override
    public Boolean add(DeviceDTO dto) throws Exception {
        return putDevice(dto);
    }

    @Override
    public Boolean updateDevice(UpdateDeviceDTO dto) throws Exception {

        DeviceType deviceType = deviceTypeService.getById(dto.getDeviceTypeId());
        if (null == deviceType) {
            throw new ValidFailedException("未找到该设备类型！请检查！");
        }

        Device device = JSONObject.parseObject(JSONObject.toJSONString(dto), Device.class);

        return update(
                Wrappers.<Device>lambdaUpdate()
                        .set(Device::getDeviceTypeId, device.getDeviceTypeId())
                        .set(StringUtils.isNotBlank(device.getRemark()), Device::getRemark, device.getRemark())
                        .set(null != device.getLoginDate(), Device::getLoginDate, device.getLoginDate())
                        .set(StringUtils.isNotBlank(device.getLotCode()), Device::getLotCode, device.getLotCode())
                        .eq(Device::getId, device.getId())
        );
    }

    @Override
    public List<Device> getDeviceByRegion(GetDeviceByRegionDTO dto) {
        return this.list(Wrappers.<Device>lambdaQuery().in(Device::getRegionId, dto.getRegionIds()));
    }

    @Override
    public List<Device> getDeviceByDeviceType(List<Integer> typeIds) {
        return this.list(Wrappers.<Device>lambdaQuery().in(Device::getDeviceTypeId, typeIds));
    }

    @Override
    public ResponseWrap<PageVo<DeviceVO>> devicePage(DevicePageDTO dto) {

        IPage<Device> devicePage = page(new Page<>(dto.getPageNum(), dto.getPageSize())
                , Wrappers.<Device>lambdaQuery()
                        .eq(StringUtils.isNotBlank(dto.getTag()), Device::getTag, StringUtils.isNotBlank(dto.getTag()) ? dto.getTag() : null)
                        .eq(null != dto.getRegionId(), Device::getRegionId, dto.getRegionId())
                        .eq(null != dto.getDeviceTypeId(), Device::getDeviceTypeId, dto.getDeviceTypeId())
                        .eq(StringUtils.isNotBlank(dto.getLotCode()), Device::getLotCode, StringUtils.isNotBlank(dto.getLotCode()) ? dto.getLotCode() : null)
                        .eq(null != dto.getActiveStatus(), Device::getActiveStatus, dto.getActiveStatus())
                        .ge(null != dto.getLastLoginDate() && null != dto.getNextLoginDate(), Device::getLoginDate, dto.getLastLoginDate())
                        .le(null != dto.getLastLoginDate() && null != dto.getNextLoginDate(), Device::getLoginDate, dto.getNextLoginDate())
                        .orderByDesc(Device::getId)
        );

        IPage<DeviceVO> page = new Page<>(dto.getPageNum(), dto.getPageSize());
        List<Device> devices = devicePage.getRecords();
        if (CollectionUtils.isEmpty(devices)) {
            return ResponseWrap.<DeviceVO>instance().coverToPage(page, "查询设备列表成功！");
        }

        //找到设备后获取所有的渠道信息
        RegionListDTO regionListDTO = new RegionListDTO();
        List<Integer> regionIds = new ArrayList<>();
        if (null != dto.getRegionId()) {
            regionIds.add(dto.getRegionId());
        } else {
            regionIds.addAll(devices.stream().map(Device::getRegionId).distinct().collect(Collectors.toList()));
        }
        regionListDTO.setIds(regionIds);
        ResponseWrap<List<Region>> regionList = remoteRegionApi.list(regionListDTO);
        Map<Integer, Region> regionMap = new HashMap<>();
        if (null != regionList && null != regionList.getData()) {
            regionList.getData().forEach(region -> regionMap.put(region.getId(), region));
        }

        //获取设备类型
        List<DeviceType> deviceTypes = deviceTypeService.list(
                Wrappers.<DeviceType>lambdaQuery()
                        .in(DeviceType::getId
                                , devices.stream()
                                        .map(Device::getDeviceTypeId)
                                        .distinct()
                                        .collect(Collectors.toList()))
        );

        Map<Integer, DeviceType> deviceTypeMap = new HashMap<>();
        if (CollectionUtils.isNotEmpty(deviceTypes)) {
            deviceTypes.forEach(deviceTypeObj -> deviceTypeMap.put(deviceTypeObj.getId(), deviceTypeObj));
        }

        //遍历插入输入
        List<DeviceVO> voList = devices.stream().map(deviceObj -> {
            DeviceVO vo = JSONObject.parseObject(JSONObject.toJSONString(deviceObj), DeviceVO.class);
            //vo.setMobile();
            Region region = regionMap.get(vo.getRegionId());
            if (null != region) {
                vo.setRegionName(region.getName());
            }
            DeviceType deviceType = deviceTypeMap.get(vo.getDeviceTypeId());
            if (deviceType != null) {
                vo.setDeviceTypeName(deviceType.getName());
            }
            return vo;
        }).collect(Collectors.toList());

        page.setRecords(voList);
        page.setTotal(devicePage.getTotal());
        return ResponseWrap.<DeviceVO>instance().coverToPage(page, "查询设备列表成功！");
    }

    @Override
    public Boolean delDevice(DelDeviceDTO dto) throws ValidFailedException {
        if (CollectionUtils.isEmpty(dto.getIds())) {
            throw new ValidFailedException("删除设备失败！请检查设备id是否正确！");
        }
        Boolean removeTag = Boolean.FALSE;
        if (dto.getIds().size() > 1) {
            removeTag = remove(
                    Wrappers.<Device>lambdaUpdate()
                            .in(Device::getId, dto.getIds())
                            .eq(Device::getActiveStatus, Boolean.FALSE)
            );
        } else {
            removeTag = remove(
                    Wrappers.<Device>lambdaUpdate()
                            .eq(Device::getId, dto.getIds().get(0))
                            .eq(Device::getActiveStatus, Boolean.FALSE)
            );
        }
        if (!removeTag) {
            throw new ValidFailedException("删除设备失败！");
        }
        return true;
    }

    @Override
    public ResponseWrap<Boolean> changeRegionByTag(ActiveDeviceRegionDTO dto) {
        ResponseWrap<Region> wrap = remoteRegionApi.getRegion(new GetRegionDTO(dto.getRegionId()));
        if (HttpStatus.OK.value() != wrap.getCode()) {
            return ResponseWrap.<Boolean>instance().initHttpCode(HttpStatus.BAD_REQUEST, "渠道信息错误，请检查！");
        }

        try {
            boolean updateTag = update(
                    Wrappers.<Device>lambdaUpdate()
                            .set(Device::getRegionId, dto.getRegionId())
                            .eq(Device::getTag, dto.getDeviceTag())
            );
            if (!updateTag) {
                throw new Exception("渠道信息修改失败！");
            }
        } catch (Exception e) {
            log.info("设备中心 -> 设备渠道信息修改错误！");
            return ResponseWrap.<Boolean>instance().initHttpCode(HttpStatus.BAD_REQUEST, "渠道信息修改失败！");
        }
        return ResponseWrap.<Boolean>instance().wrap(Boolean.TRUE, "渠道信息修改成功！");
    }

    @Override
    public ResponseWrap<Boolean> changeRegionById(DeviceRegionDTO dto) {
        ResponseWrap<Region> wrap = remoteRegionApi.getRegion(new GetRegionDTO(dto.getRegionId()));
        if (HttpStatus.OK.value() != wrap.getCode()) {
            return ResponseWrap.<Boolean>instance().initHttpCode(HttpStatus.BAD_REQUEST, "渠道信息错误，请检查！");
        }

        try {
            boolean updateTag = update(
                    Wrappers.<Device>lambdaUpdate()
                            .set(Device::getRegionId, dto.getRegionId())
                            .eq(Device::getId, dto.getDeviceId())
            );
            if (!updateTag) {
                throw new Exception("渠道信息修改失败！");
            }
        } catch (Exception e) {
            log.info("设备中心 -> 设备渠道信息修改错误！");
            return ResponseWrap.<Boolean>instance().initHttpCode(HttpStatus.BAD_REQUEST, "渠道信息修改失败！");
        }
        return ResponseWrap.<Boolean>instance().wrap(Boolean.TRUE, "渠道信息修改成功！");
    }

    @SneakyThrows
    @Override
    public ResponseWrap<ProviderVO> getServiceProvider(InitDeviceDTO dto) {
        Device device = getOne(Wrappers.<Device>lambdaQuery().eq(Device::getTag, dto.getTag()));
        if (null == device) {
            throw new NotFoundException("未找到该设备！");
        }
        DeviceType deviceType = deviceTypeService.getById(device.getDeviceTypeId());
        if (null == deviceType) {
            throw new ValidFailedException("未找到该设备类型！请检查！");
        }
        ResponseWrap<ProviderVO> responseWrap = remoteProviderApi.getProviderByRegionIdAndCode(new GetProviderDTO(device.getRegionId(), dto.getCountryCode()));
        if (HttpStatus.OK.value() != responseWrap.getCode()) {
            return responseWrap;
        }
        ProviderVO data = responseWrap.getData();
        data.setEncrypt(deviceType.getIsEncrypt());
        responseWrap.setData(data);
        return responseWrap;
    }

    @SneakyThrows
    @Override
    public ResponseWrap<Void> addBatch(AddBatchDeviceDTO deviceDTO) {
        //获取设备类型信息
        DeviceType deviceType = deviceTypeService.getById(deviceDTO.getDeviceTypeId());
        if (null == deviceType) {
            throw new ValidFailedException("未找到该设备类型！请检查！");
        }
        //获取设备的渠道信息
        ResponseWrap<Region> regionWrap = remoteRegionApi.getRegion(new GetRegionDTO(deviceDTO.getRegionId()));
        if (HttpStatus.OK.value() != regionWrap.getCode()) {
            throw new ValidFailedException("渠道信息错误！请检查！");
        }
        List<AddDeviceExeclDTO> dtoList = deviceDTO.getTagList();
        List<String> collect = dtoList.stream().collect(Collectors.groupingBy(AddDeviceExeclDTO::getTag, Collectors.counting()))
                .entrySet().stream().filter(entry -> entry.getValue() > 1)
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());
        if (!collect.isEmpty()) {
            return ResponseWrap.<Void>instance().initHttpCode(HttpStatus.BAD_REQUEST, JSONObject.toJSONString(collect) + ",execl设备识别号重复");
        }
        List<String> tagList = dtoList.stream().map(AddDeviceExeclDTO::getTag).collect(Collectors.toList());
        List<Device> replaceList = list(Wrappers.<Device>lambdaQuery().in(Device::getTag, tagList));
        if (!replaceList.isEmpty()) {
            List<String> replaceTagList = replaceList.stream().map(Device::getTag).collect(Collectors.toList());
            return ResponseWrap.<Void>instance().initHttpCode(HttpStatus.BAD_REQUEST, JSONObject.toJSONString(replaceTagList) + ",数据库已存在，不能重复添加");
        }
        boolean isAutoActive = deviceType.getIsAutoActive() == Boolean.TRUE;
        List<Device> deviceList = tagList.stream().map(tag -> {
            Device device = new Device();
            device.setLotCode(deviceDTO.getLotCode());
            device.setRegionId(deviceDTO.getRegionId());
            device.setSignCode(deviceDTO.getSignCode());
            device.setTag(tag);
            device.setLoginDate(LocalDateTime.now());
            device.setDeviceTypeId(deviceDTO.getDeviceTypeId());
            device.setActiveStatus(isAutoActive);
            device.setRemark(deviceDTO.getRemark());
            return device;
        }).collect(Collectors.toList());
        boolean flag = saveBatch(deviceList);
        if (!flag) {
            return ResponseWrap.<Void>instance().initHttpCode(HttpStatus.BAD_REQUEST, "设备批量入库失败");
        }
        if (isAutoActive) {
            List<ActiveDevice> activeDeviceList = tagList.stream().map(tag ->
                            new ActiveDevice().setDeviceTag(tag).setUserId(-1L)
                                    .setCanUse(Boolean.TRUE).setRemark("云管家入库自动激活"))
                    .collect(Collectors.toList());
            activeDeviceService.saveBatch(activeDeviceList);
        }
        return ResponseWrap.<Void>instance().initHttpCode(HttpStatus.OK, "设备批量入库成功");
    }

    @Override
    public ResponseWrap<List<Device>> getDeviceByTags(GetDeviceByTagsDTO dto) {
        List<String> tags = dto.getDeviceTags();
        List<Device> list = this.list(Wrappers.<Device>lambdaQuery().in(Device::getTag, tags));
        if (CollectionUtils.isEmpty(list)) {
            return ResponseWrap.<List<Device>>instance().initHttpCode(HttpStatus.BAD_REQUEST, "设备编号不正确");
        }
        Map<String, List<Device>> collect = list.stream().collect(Collectors.groupingBy(Device::getTag));
        List<String> notInTag = tags.stream().filter(tag -> null == collect.get(tag)).collect(Collectors.toList());
        if (!CollectionUtils.isEmpty(notInTag)) {
            return ResponseWrap.<List<Device>>instance().initHttpCode(HttpStatus.BAD_REQUEST, JSONObject.toJSONString(notInTag) + ",设备编号不存在");
        }
        return ResponseWrap.<Device>instance().list(list, "查询成功！");
    }

    /**
     * 模糊查询设备信息
     *
     * @param deviceTag
     * @return
     */
    @Override
    public List<Device> matchDeviceByTag(String deviceTag) {
        return this.list(Wrappers.<Device>lambdaQuery().like(Device::getTag, deviceTag));
    }

    /**
     * 根据渠道和设备类型查询
     *
     * @param deviceTypeIds
     * @param regionId
     * @return
     */
    @Override
    public ResponseWrap<List<Device>> getDeviceByRegionIdAndType(List<Integer> deviceTypeIds, Integer regionId) {
        List<Device> list = this.list(Wrappers.<Device>lambdaQuery()
                .in(CollectionUtils.isNotEmpty(deviceTypeIds), Device::getDeviceTypeId, deviceTypeIds)
                .eq(null != regionId, Device::getRegionId, regionId)
        );
        return ResponseWrap.<List<Device>>instance().ok(list, "查询成功！");
    }

    /**
     * 获取设备资源信息
     *
     * @param deviceTag
     * @return
     */
    @Override
    public ResponseWrap<DeviceResourceVO> getDeviceResourceByTag(String deviceTag) {
        Device device = this.getOne(Wrappers.<Device>lambdaQuery()
                .eq(Device::getTag, deviceTag)
        );
        if (null == device) {
            return ResponseWrap.<DeviceResourceVO>instance().initHttpCode(HttpStatus.NOT_FOUND, "设备信息不存在！");
        }
        DeviceResourceVO vo = new DeviceResourceVO();
        vo.setRegionId(device.getRegionId());
        ResponseWrap<List<DeviceSkydriveBalance>> listResponseWrap = deviceSkydriveBalanceService.queryBalancesByTag(deviceTag);

        //查询网盘记录
        List<DeviceSkydriveBalance> skydriveBalanceList = listResponseWrap.getData();
        Map<Integer, Region> regionIdMap = new HashMap<>();
        if (CollectionUtils.isNotEmpty(skydriveBalanceList)) {
            List<Integer> regionIds = skydriveBalanceList.stream().map(DeviceSkydriveBalance::getRegionId).distinct().collect(Collectors.toList());
            ResponseWrap<List<Region>> responseWrap = remoteRegionApi.list(new RegionListDTO(regionIds));
            if (HttpStatus.OK.value() != responseWrap.getCode()) {
                return ResponseWrap.<DeviceResourceVO>instance().initHttpCode(HttpStatus.BAD_REQUEST, "查询区域信息失败");
            }
            List<Region> regionList = responseWrap.getData();
            if (CollectionUtils.isNotEmpty(regionList)) {
                regionIdMap = regionList.stream().collect(Collectors.toMap(Region::getId, region -> region));
            }
            Map<Integer, Region> finalRegionIdMap = regionIdMap;
            List<SkyDriveBalanceModel> modelList = skydriveBalanceList.stream().map(deviceSkydriveBalance -> {
                SkyDriveBalanceModel model = new SkyDriveBalanceModel();
                BeanUtils.copyProperties(deviceSkydriveBalance, model);
                Region region = finalRegionIdMap.get(deviceSkydriveBalance.getRegionId());
                if (null != region) {
                    model.setRegionName(region.getName());
                }
                return model;
            }).collect(Collectors.toList());
            vo.setSkyDriveBalanceList(modelList);
        }

        //查询语音包
        List<DeviceVoiceBalance> deviceVoiceBalanceList = deviceVoiceBalanceService.queryByTagAndRegionId(deviceTag, device.getRegionId());
        if (CollectionUtils.isNotEmpty(deviceVoiceBalanceList)) {
            BigDecimal totalAvailableTime = deviceVoiceBalanceList.stream().map(DeviceVoiceBalance::getAvailableTime).reduce(BigDecimal::add).get();
            BigDecimal totalUsedTime = deviceVoiceBalanceList.stream().map(DeviceVoiceBalance::getUsedTime).reduce(BigDecimal::add).get();
            BigDecimal totalTime = deviceVoiceBalanceList.stream().map(DeviceVoiceBalance::getTotalTime).reduce(BigDecimal::add).get();
            VoiceBalanceModel model = new VoiceBalanceModel();
            DeviceVoiceBalance balance = deviceVoiceBalanceList.get(0);
            BeanUtils.copyProperties(balance, model);
            model.setAvailableTime(totalAvailableTime);
            model.setUsedTime(totalUsedTime);
            model.setTotalTime(totalTime);
            //语音包废除 写死一个值让前段过渡余额校验
            model.setAvailableTime(new BigDecimal(9999));
            Region region = regionIdMap.get(balance.getRegionId());
            if (null != region) {
                model.setRegionName(region.getName());
            }
            vo.setVoiceBalanceModel(model);
        }
        //查询优惠劵信息
        List<DeviceCouponRel> relList = deviceCouponRelService.queryRelByTag(deviceTag);
        if (CollectionUtils.isNotEmpty(relList)) {
            List<Long> couponIdList = relList.stream().map(DeviceCouponRel::getCouponId).distinct().collect(Collectors.toList());
            ResponseWrap<List<CouponDetailVO>> responseWrap = remoteActivityApi.getCouponListByIds(new CouponIdsDTO(couponIdList));
            if (HttpStatus.OK.value() != responseWrap.getCode()) {
                return ResponseWrap.<DeviceResourceVO>instance().initHttpCode(HttpStatus.BAD_REQUEST, "查询优惠劵信息失败！");
            }
            List<CouponDetailVO> couponDetailVOList = responseWrap.getData();
            if (CollectionUtils.isNotEmpty(couponDetailVOList)) {
                List<CouponInfo> infoList = this.getInfoList(couponDetailVOList);
                vo.setCouponInfoList(infoList);
            }
        }
        return ResponseWrap.<DeviceResourceVO>instance().ok(vo, "获取设备资源信息成功！");
    }

    /**
     * 查询优惠劵信息
     *
     * @param dto
     * @return
     */
    @SneakyThrows
    @Override
    public List<CouponInfo> getCouponList(GetCouponListDTO dto) {
        //查询优惠劵信息
        List<DeviceCouponRel> relList = deviceCouponRelService.queryRelByTag(dto.getDeviceTag());
        if (CollectionUtils.isNotEmpty(relList)) {
            List<Long> couponIdList = relList.stream().map(DeviceCouponRel::getCouponId).distinct().collect(Collectors.toList());
            ResponseWrap<List<CouponDetailVO>> responseWrap;
            if (StringUtils.isNotBlank(dto.getResourcesType())) {
                CouponIdsAndTypeDTO typeDTO = new CouponIdsAndTypeDTO();
                typeDTO.setCouponIds(couponIdList);
                typeDTO.setCouponType(dto.getResourcesType());
                responseWrap = remoteActivityApi.getCouponListByIdsAndType(typeDTO);
            } else {
                responseWrap = remoteActivityApi.getCouponListByIds(new CouponIdsDTO(couponIdList));
            }
            if (HttpStatus.OK.value() != responseWrap.getCode()) {
                throw new NotFoundException("查询优惠劵信息失败！");
            }
            List<CouponDetailVO> couponDetailVOList = responseWrap.getData();
            log.info("返回数据为：{}", JSONObject.toJSONString(couponDetailVOList));
            return this.getInfoList(couponDetailVOList);
        }
        return new ArrayList<CouponInfo>();
    }

    @Override
    public PageVo<DeviceUserWalletVO> getDeviceUserWallet(DeviceUserWalletPageDTO dto) {
        //构建分页查询
        Long endPageSize = dto.getPageNum() * dto.getPageSize().longValue();
        Long startPageSize = (dto.getPageNum() - 1) * dto.getPageSize().longValue();

        //查询列表
        List<DeviceUserWalletVO> list = baseMapper.queryList(dto, endPageSize, startPageSize);
        //获取渠道名 返回VO
        List<DeviceUserWalletVO> collect = list.stream().map(this::getRegion).collect(Collectors.toList());
        //封装为Page返回对象
        PageVo<DeviceUserWalletVO> pageVo = new PageVo<>();
        pageVo.setData(collect);
        pageVo.setPageNum(Long.valueOf(dto.getPageNum()));
        pageVo.setPageSize(Long.valueOf(dto.getPageSize()));
        //总数
        pageVo.setTotal(baseMapper.queryListCount(dto));
        return pageVo;
    }

    @Override
    public PageVo<DeviceActivityVO> getDeviceActivityList(DeviceUserWalletPageDTO dto) {
        //构建分页查询
        Long endPageSize = dto.getPageNum() * dto.getPageSize().longValue();
        Long startPageSize = (dto.getPageNum() - 1) * dto.getPageSize().longValue();

        //查询列表
        List<DeviceActivityVO> list = baseMapper.getDeviceActivityList(dto, endPageSize, startPageSize);
        //获取渠道名 返回VO
        List<DeviceActivityVO> collect = list.stream().map(deviceActivityVO -> getDeviceActivityInfo(deviceActivityVO)).collect(Collectors.toList());
        //封装为Page返回对象
        PageVo<DeviceActivityVO> pageVo = new PageVo<>();
        pageVo.setData(collect);
        pageVo.setPageNum(Long.valueOf(dto.getPageNum()));
        pageVo.setPageSize(Long.valueOf(dto.getPageSize()));
        //总数
        pageVo.setTotal(baseMapper.getDeviceActivityCount(dto));
        return pageVo;
    }

    @Override
    public void qaAddDevice(DeviceAddQaDTO dto) {
        //获取设备类型信息
        DeviceType deviceType = deviceTypeService.getOne(Wrappers.<DeviceType>lambdaQuery().eq(DeviceType::getCode, dto.getDeviceTypeCode()));

        if (deviceType == null) {
            throw new BusinessException("设备类型不存在,code:" + dto.getDeviceTypeCode());
        }

        Device device = new Device();
        device.setDeviceTypeId(deviceType.getId());
        device.setLotCode("QA" + LocalDateTime.now().format(DateTimeFormatter.ISO_DATE));
        Integer regionId = null;
        if (dto.getDeviceTypeCode().contains("scanpen")) {
            regionId = 86;
        } else if ("tws".equals(dto.getDeviceTypeCode())) {
            regionId = 67;
        } else {
            regionId = defaultRegion.getRegionId();
        }
        device.setRegionId(regionId);
        device.setSignCode("FC08204D123SWSD12");
        device.setTag(dto.getIc());
        device.setRemark("QA工具自动同步设备");
        try {
            save(device);
        } catch (Exception e) {
            log.info("设备中心 -> 添加设备异常：", e);
            throw new ValidFailedException("入库失败！");
        }
    }

    @Override
    public DeviceDetailDTO getDeviceByTag(String deviceTag) {
        DeviceDetailDTO detailDTO = new DeviceDetailDTO();
        Device device = this.getOne(Wrappers.<Device>lambdaQuery().eq(Device::getTag, deviceTag));
        if (device == null) {
            throw new BusinessException("云管家设备不存在：" + deviceTag);
        }
        DeviceType deviceType = deviceTypeService.getById(device.getDeviceTypeId());
        if (deviceType == null) {
            throw new BusinessException("设备类型不存在，deviceTag: " + deviceTag + ", deviceTypeId: " + device.getDeviceTypeId());
        }
        ActiveDevice activeDevice = activeDeviceService.getOne(Wrappers.<ActiveDevice>lambdaQuery().eq(ActiveDevice::getDeviceTag, deviceTag));
        ResponseWrap<Region> region = remoteRegionApi.getRegion(GetRegionDTO.builder().regionId(device.getRegionId()).build());
        detailDTO.setDevice(device);
        detailDTO.setDeviceType(deviceType);
        detailDTO.setActiveDevice(activeDevice);
        detailDTO.setRegion(region.getData());
        return detailDTO;
    }

    //组装返回参数
    private DeviceActivityVO getDeviceActivityInfo(DeviceActivityVO deviceActivityVO) {
        if (null != deviceActivityVO.getRegionId()) {
            ResponseWrap<Region> region = remoteRegionApi.getRegion(GetRegionDTO.builder().regionId(deviceActivityVO.getRegionId()).build());
            if (HttpStatus.OK.value() == region.getCode())
                deviceActivityVO.setRegionName(region.getData().getName());
        }
        //设备可用状态
        ActiveDevice one = activeDeviceService.getOne(Wrappers.<ActiveDevice>lambdaQuery().eq(ActiveDevice::getDeviceTag, deviceActivityVO.getTag()));
        deviceActivityVO.setCanUse(false);
        if (null != one) {
            deviceActivityVO.setCanUse(one.getCanUse());
        }
        deviceActivityVO.setDeviceTypeName(deviceTypeService.getOne(Wrappers.<DeviceType>lambdaQuery().eq(null != deviceActivityVO.getDeviceTypeId(), DeviceType::getId, deviceActivityVO.getDeviceTypeId())).getName());
        //项目中不存在普通会员等级 没有等级视为普通会员
        if (StringUtils.isEmpty(deviceActivityVO.getVipLevel()) && StringUtils.isNotEmpty(deviceActivityVO.getMobile())) {
            deviceActivityVO.setVipLevel("普通会员");
            deviceActivityVO.setEndTime("永久");
        }
        return deviceActivityVO;
    }

    //查询渠道名
    private DeviceUserWalletVO getRegion(DeviceUserWalletVO deviceUserWalletVO) {
        if (null == deviceUserWalletVO.getRegionId()) {
            return deviceUserWalletVO;
        }
        deviceUserWalletVO.setRegion(remoteRegionApi.getRegion(GetRegionDTO.builder().regionId(deviceUserWalletVO.getRegionId()).build()).getData().getName());
        return deviceUserWalletVO;
    }


    /**
     * 过滤优惠劵数据
     *
     * @param couponDetailVOList
     * @return
     */
    private List<CouponInfo> getInfoList(List<CouponDetailVO> couponDetailVOList) {
        LocalDateTime now = LocalDateTime.now();
        List<CouponInfo> infoList = new ArrayList<>();
        if (CollectionUtils.isNotEmpty(couponDetailVOList)) {
            for (CouponDetailVO couponDetailVO : couponDetailVOList) {
                if (!couponDetailVO.getStatus()) {
                    continue;
                }
                LocalDateTime beginTime = couponDetailVO.getBeginTime();
                if (null != beginTime) {
                    if (beginTime.isAfter(now)) {
                        continue;
                    }
                }
                CouponInfo info = new CouponInfo();
                BeanUtils.copyProperties(couponDetailVO, info);
                infoList.add(info);
            }
        }
        log.info("结果数据为：{}", JSONObject.toJSONString(infoList));
        return infoList;
    }
}
