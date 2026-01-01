package cn.acheng1314.device.service.impl;

import acheng1314.cn.exceptions.NotFoundException;
import acheng1314.cn.exceptions.ValidFailedException;
import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.device.dto.*;
import cn.acheng1314.device.entity.*;
import cn.acheng1314.device.mapper.AppLogMapper;
import cn.acheng1314.device.service.*;
import cn.acheng1314.device.vo.AppLogVO;
import cn.acheng1314.region.dto.GetRegionDTO;
import cn.acheng1314.region.dto.RegionListDTO;
import cn.acheng1314.region.entity.Region;
import cn.acheng1314.region.feign.RemoteRegionApi;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 升级相关，app升级或设备升级
 */
@Service
@Slf4j
public class AppLogServiceImpl extends ServiceImpl<AppLogMapper, AppLog> implements IAppLogService {

    @Autowired
    private IDeviceService deviceService;

    @Autowired
    private RemoteRegionApi remoteRegionApi;

    @Autowired
    private IAppLogDeviceTagService appLogDeviceTagService;

    @Autowired
    private IAppTypeService appTypeService;

    @Autowired
    private IDeviceTypeService deviceTypeService;

    @SneakyThrows
    @Override
    public ResponseWrap<List<AppLogVO>> getAppUpdate(GetAppUpdateDTO dto) {
        Device device = deviceService.getOne(Wrappers.<Device>lambdaQuery().eq(Device::getTag, dto.getTag()));
        if (null == device) {
            throw new NotFoundException("未找到该设备！请检查！");
        }

        ResponseWrap<List<Region>> regionResult = remoteRegionApi.list(new RegionListDTO(Collections.singletonList(device.getRegionId())));
        if (HttpStatus.OK.value() != regionResult.getCode()) {
            throw new NotFoundException("设备渠道信息错误！请检查！");
        }

        //获取当前设备所有apk的正式版本最新版
        if (CollectionUtils.isEmpty(dto.getVersions())) {
            return getOpenApps(dto, device);
        }

        //获取该设备对应的app类型
        List<AppType> appTypes = appTypeService.getByDeviceType(device.getDeviceTypeId());
        if (CollectionUtils.isEmpty(appTypes)) {
            throw new NotFoundException("未找更新！");
        }

        List<AppLog> appLogs = new ArrayList<>();

        //获取该设备对应的渠道和app类型的更新
        for (AppType appType : appTypes) {
            Integer tmpVersion = null;
            for (AppVersionDTO version : dto.getVersions()) {
                if (version.getPackageName().equals(appType.getName())) {
                    tmpVersion = version.getVersion();
                }
            }

            List<AppLog> tmpAppLogs = this.list(
                    Wrappers.<AppLog>lambdaQuery()
                            .eq(AppLog::getAppTypeId, appType.getId())
                            .eq(AppLog::getRegionId, device.getRegionId())
                            .eq(AppLog::getDeviceType, device.getDeviceTypeId())
                            .gt(null != tmpVersion, AppLog::getAppVersion, tmpVersion)
                            .orderByDesc(AppLog::getId)
            );

            //未找到该类型的app
            if (CollectionUtils.isEmpty(tmpAppLogs)) {
                continue;
            }

            for (AppLog appLog : tmpAppLogs) {
                //正式版，直接返回
                if (Boolean.FALSE.equals(appLog.getIsBeta())) {
                    appLogs.add(appLog);
                    break;
                } else {
                    //检查测试版本是否包含该设备
                    List<AppLogDeviceTag> appLogDeviceTags = appLogDeviceTagService.list(
                            Wrappers.<AppLogDeviceTag>lambdaQuery()
                                    .eq(AppLogDeviceTag::getAppLogId, appLog.getId())
                                    .eq(AppLogDeviceTag::getDeviceTag, dto.getTag())
                    );
                    if (CollectionUtils.isNotEmpty(appLogDeviceTags)) {
                        appLogs.add(appLog);
                        break;
                    }
                }
            }
        }

        List<Integer> appTypeIds = appLogs.stream().filter(appLog -> null != appLog.getAppTypeId()).map(AppLog::getAppTypeId).distinct().collect(Collectors.toList());

        appTypes = appTypes.stream().filter(appType -> appTypeIds.contains(appType.getId())).collect(Collectors.toList());

        Map<Integer, AppType> appTypeMap = appTypes.stream().collect(Collectors.toMap(AppType::getId, appType -> appType));

        //包装数据为appLogVo
        List<AppLogVO> appLogVOList = appLogs.stream().map(
                appLog -> {
                    AppLogVO appLogVO = JSONObject.parseObject(JSONObject.toJSONString(appLog), AppLogVO.class);
                    if (CollectionUtils.isNotEmpty(appTypeMap) && null != appTypeMap.get(appLog.getAppTypeId())) {
                        appLogVO.setAppTypeName(appTypeMap.get(appLog.getAppTypeId()).getName());
                    }
                    return appLogVO;
                }
        ).collect(Collectors.toList());

        return ResponseWrap.<AppLogVO>instance().wrap(appLogVOList, "获取升级信息成功！");
    }

    /**
     * 获取当前渠道的设备的最新正式版apk
     *
     * @param dto
     * @param device
     * @return
     */
    private ResponseWrap<List<AppLogVO>> getOpenApps(GetAppUpdateDTO dto, Device device) {
        String inSql = String.format("SELECT MAX(id) FROM t_app_log " +
                        "where device_type = %s " +
                        "and region_id = %s " +
                        "and is_beta = false " +
                        "GROUP BY app_type_id",
                device.getDeviceTypeId(),
                device.getRegionId()
        );

        List<AppLog> list = list(
                Wrappers.<AppLog>lambdaQuery()
                        .inSql(AppLog::getId, inSql)
                        .orderByDesc(AppLog::getId)
        );

        if (CollectionUtils.isEmpty(list)) {
            return ResponseWrap.<List<AppLogVO>>instance().initHttpCode(HttpStatus.NOT_FOUND, "未找到对应更新！");
        }

        List<Integer> appTypeIds = list.stream().filter(appLog -> null != appLog.getAppTypeId()).map(AppLog::getAppTypeId).distinct().collect(Collectors.toList());
        Collection<AppType> appTypes = appTypeService.listByIds(appTypeIds);
        Map<Integer, AppType> appTypeMap = appTypes.stream().collect(Collectors.toMap(AppType::getId, appType -> appType));

        //包装数据为appLogVo
        List<AppLogVO> appLogVOList = list.stream().map(
                appLog -> {
                    AppLogVO appLogVO = JSONObject.parseObject(JSONObject.toJSONString(appLog), AppLogVO.class);
                    if (CollectionUtils.isNotEmpty(appTypeMap) && null != appTypeMap.get(appLog.getAppTypeId())) {
                        appLogVO.setAppTypeName(appTypeMap.get(appLog.getAppTypeId()).getName());
                    }
                    return appLogVO;
                }
        ).collect(Collectors.toList());

        return ResponseWrap.<List<AppLogVO>>instance().wrap(appLogVOList, "获取app更新成功！");
    }


    @SneakyThrows
    @Override
    public ResponseWrap<Boolean> addUpdate(AddAppUpdateDTO dto) {
        AppType appType = appTypeService.getById(dto.getAppTypeId());
        if (null == appType) {
            throw new ValidFailedException("没找到对应的app类型！");
        }

        ResponseWrap<Region> regionResult = remoteRegionApi.getRegion(new GetRegionDTO(dto.getRegionId()));
        if (HttpStatus.OK.value() != regionResult.getCode()) {
            throw new ValidFailedException("没找到对应的设备渠道信息！");
        }

        if (!regionResult.getData().getIsCompany().equals(dto.getIsCompany())) {
            throw new ValidFailedException("渠道信息和企业信息不匹配，请检查！");
        }

        DeviceType deviceType = deviceTypeService.getById(dto.getDeviceType());
        if (null == deviceType) {
            throw new ValidFailedException("设备类型错误，请检查！");
        }

        int count = count(
                Wrappers.<AppLog>lambdaQuery()
                        .eq(AppLog::getAppTypeId, dto.getAppTypeId())
                        .eq(AppLog::getRegionId, dto.getRegionId())
                        .eq(AppLog::getDeviceType, dto.getDeviceType())
                        .ge(AppLog::getAppVersion, dto.getAppVersion())
        );
        if (count > 0) {
            throw new ValidFailedException("app版本不正确，请检查！");
        }
        if (dto.getIsBeta().booleanValue()) {
            //测试版本，校验设备tag是否在改类型和渠道下
            List<Device> deviceList = deviceService.list(Wrappers.<Device>lambdaQuery()
                    .eq(Device::getDeviceTypeId, deviceType.getId())
                    .eq(Device::getRegionId, regionResult.getData().getId())
                    .in(Device::getTag, dto.getTags())
            );
            if (CollectionUtils.isEmpty(deviceList)) {
                throw new ValidFailedException(JSONObject.toJSONString(dto.getTags()) + ",输入设备编号有误，请检查");
            }
            if (deviceList.size() < dto.getTags().size()) {
                Map<String, List<Device>> listMap = deviceList.stream().collect(Collectors.groupingBy(Device::getTag));
                List<String> notInTagList = dto.getTags().stream().map(tag -> {
                    if (CollectionUtils.isEmpty(listMap.get(tag))) {
                        return tag;
                    }
                    return null;
                }).filter(Objects::nonNull).collect(Collectors.toList());
                throw new ValidFailedException(JSONObject.toJSONString(notInTagList) + ",输入设备编号有误，请检查");
            }
        }

        try {
            AppLog appLog = JSONObject.parseObject(JSONObject.toJSONString(dto), AppLog.class);
            if (save(appLog)) {
                if (CollectionUtils.isNotEmpty(dto.getTags())) {
                    try {
                        List<AppLogDeviceTag> appLogDeviceTags = dto.getTags().stream().distinct().map(tag -> {
                            AppLogDeviceTag appLogDeviceTag = new AppLogDeviceTag();
                            appLogDeviceTag.setDeviceTag(tag);
                            appLogDeviceTag.setAppLogId(appLog.getId());
                            return appLogDeviceTag;
                        }).collect(Collectors.toList());
                        appLogDeviceTagService.saveBatch(appLogDeviceTags);
                        return ResponseWrap.<Boolean>instance().wrap(Boolean.TRUE, "添加app更新成功！");
                    } catch (Exception e) {
                        log.info("设备服务 -> 插入指定设备更新错误！错误：", e);
                        removeById(appLog.getId());
                    }
                }
                return ResponseWrap.<Boolean>instance().wrap(Boolean.TRUE, "添加app更新成功！");
            }
        } catch (Exception e) {
            log.info("设备服务 -> 添加app更新记录失败，原因：", e);
        }
        throw new ValidFailedException("添加app更新失败，请检查！");
    }


    @SneakyThrows
    @Override
    public ResponseWrap<Boolean> updateAppLog(UpdateAppUpdateDTO dto) {
        try {
            if (update(
                    Wrappers.<AppLog>lambdaUpdate()
                            .set(AppLog::getAppName, dto.getAppName())
                            .set(AppLog::getUrl, dto.getUrl())
                            .set(AppLog::getUpdateTag, dto.getUpdateTag())
                            .eq(AppLog::getId, dto.getId())
            )) {
                appLogDeviceTagService.removeById(dto.getId());

                if (CollectionUtils.isNotEmpty(dto.getTags())) {
                    try {
                        List<AppLogDeviceTag> appLogDeviceTags = dto.getTags().stream().distinct().map(tag -> {
                            AppLogDeviceTag appLogDeviceTag = new AppLogDeviceTag();
                            appLogDeviceTag.setDeviceTag(tag);
                            appLogDeviceTag.setAppLogId(dto.getId());
                            return appLogDeviceTag;
                        }).collect(Collectors.toList());
                        appLogDeviceTagService.saveBatch(appLogDeviceTags);
                    } catch (Exception e) {
                        log.info("设备服务 -> 插入指定设备更新错误！错误：", e);
                    }
                }
                return ResponseWrap.<Boolean>instance().wrap(Boolean.TRUE, "修改app更新成功！");
            }
        } catch (Exception e) {
            log.info("设备服务 -> 修改app更新记录出错，错误：", e);
        }
        throw new ValidFailedException("修改app更新，请检查！");
    }

    @SneakyThrows
    @Override
    @Transactional(rollbackFor = Exception.class)
    public ResponseWrap<Boolean> delAppLog(DelAppUpdateDTO dto) {
        try {
            if (CollectionUtils.isNotEmpty(dto.getIds()) && removeByIds(dto.getIds())) {
                appLogDeviceTagService.removeByIds(dto.getIds());
                return ResponseWrap.<Boolean>instance().wrap(Boolean.TRUE, "删除app更新成功！");
            }
        } catch (Exception e) {
            log.info("设备服务 -> 删除app更新失败，错误：", e);
            throw new ValidFailedException("删除app更新失败，或app更新已被删除！");
        }
        return ResponseWrap.<Boolean>instance().initHttpCode(HttpStatus.BAD_REQUEST, "删除app更新失败！");
    }

    @Override
    public ResponseWrap<PageVo<AppLogVO>> getAppUpdatePage(PageAppUpdateDTO dto) {
        IPage<AppLog> appLogPage = page(new Page<>(dto.getPageNum(), dto.getPageSize()),
                Wrappers.<AppLog>lambdaQuery()
                        .like(StringUtils.isNotEmpty(dto.getAppName()), AppLog::getAppName, dto.getAppName())
                        .eq(null != dto.getAppTypeId(), AppLog::getAppTypeId, dto.getAppTypeId())
                        .eq(null != dto.getRegionId(), AppLog::getRegionId, dto.getRegionId())
                        .eq(null != dto.getIsBeta(), AppLog::getIsBeta, dto.getIsBeta())
                        .eq(null != dto.getAppVersion(), AppLog::getAppVersion, dto.getAppVersion())
                        .eq(null != dto.getDeviceType(), AppLog::getDeviceType, dto.getDeviceType())
                        .eq(null != dto.getUpdateTag(), AppLog::getUpdateTag, dto.getUpdateTag())
                        .eq(null != dto.getIsCompany(), AppLog::getIsCompany, dto.getIsCompany())
                        .orderByDesc(AppLog::getId)
        );

        List<AppLog> appLogList = appLogPage.getRecords();

        if (CollectionUtils.isEmpty(appLogList)) {
            return ResponseWrap.<AppLogVO>instance().coverToPage(new Page<>(dto.getPageNum(), dto.getPageSize()), "获取数据成功！");
        }

        //数据聚合
        List<Integer> appTypeIds = appLogList.stream().filter(appLog -> null != appLog.getAppTypeId()).map(AppLog::getAppTypeId).distinct().collect(Collectors.toList());
        List<Integer> regionIds = appLogList.stream().filter(appLog -> null != appLog.getRegionId()).map(AppLog::getRegionId).distinct().collect(Collectors.toList());
        List<Integer> deviceTypeIds = appLogList.stream().filter(appLog -> null != appLog.getDeviceType()).map(AppLog::getDeviceType).distinct().collect(Collectors.toList());
        //测试版本
        List<Long> appLogIds = appLogList.stream().filter(appLog -> Boolean.TRUE.equals(appLog.getIsBeta())).map(AppLog::getId).distinct().collect(Collectors.toList());

        Collection<AppType> appTypes = appTypeService.listByIds(appTypeIds);

        Collection<DeviceType> deviceTypes = deviceTypeService.listByIds(deviceTypeIds);

        Map<Integer, AppType> appTypeMap = appTypes.stream().collect(Collectors.toMap(AppType::getId, appType -> appType));
        Map<Integer, Region> regionMap = null;

        if (!regionIds.isEmpty()) {
            ResponseWrap<List<Region>> regionWrapper = remoteRegionApi.list(new RegionListDTO(regionIds));
            if (HttpStatus.OK.value() == regionWrapper.getCode()) {
                regionMap = regionWrapper.getData().stream().collect(Collectors.toMap(Region::getId, region -> region));
            }
        }

        Map<Integer, DeviceType> deviceTypeMap = deviceTypes.stream().collect(Collectors.toMap(DeviceType::getId, deviceType -> deviceType));

        Map<Integer, Region> finalRegionMap = regionMap;

        List<AppLogDeviceTag> logDeviceTags = null;
        if (CollectionUtils.isNotEmpty(appLogIds)) {
            logDeviceTags = appLogDeviceTagService.list(Wrappers.<AppLogDeviceTag>lambdaQuery().in(AppLogDeviceTag::getAppLogId, appLogIds));
        }
        Map<Long, List<String>> logDeviceTagMap = new HashMap<>();
        if (CollectionUtils.isNotEmpty(logDeviceTags)) {
            Map<Long, List<AppLogDeviceTag>> tagListMap = logDeviceTags.stream().collect(Collectors.groupingBy(AppLogDeviceTag::getAppLogId));
            for (Map.Entry<Long, List<AppLogDeviceTag>> entry : tagListMap.entrySet()) {
                List<String> deviceTagList = entry.getValue().stream().map(AppLogDeviceTag::getDeviceTag).collect(Collectors.toList());
                logDeviceTagMap.put(entry.getKey(), deviceTagList);
            }
        }

        //包装数据为appLogVo
        List<AppLogVO> appLogVOList = appLogList.stream().map(
                appLog -> {
                    AppLogVO appLogVO = JSONObject.parseObject(JSONObject.toJSONString(appLog), AppLogVO.class);
                    if (CollectionUtils.isNotEmpty(appTypeMap) && null != appTypeMap.get(appLog.getAppTypeId())) {
                        appLogVO.setAppTypeName(appTypeMap.get(appLog.getAppTypeId()).getName());
                    }
                    if (CollectionUtils.isNotEmpty(finalRegionMap) && null != finalRegionMap.get(appLog.getRegionId())) {
                        appLogVO.setRegionName(finalRegionMap.get(appLog.getRegionId()).getName());
                    }
                    if (CollectionUtils.isNotEmpty(deviceTypeMap) && null != deviceTypeMap.get(appLog.getDeviceType())) {
                        appLogVO.setDeviceTypeName(deviceTypeMap.get(appLog.getDeviceType()).getName());
                    }
                    appLogVO.setUpdateDevice(logDeviceTagMap.get(appLogVO.getId()));
                    return appLogVO;
                }
        ).collect(Collectors.toList());

        IPage<AppLogVO> appLogVoPage = new Page<>(dto.getPageNum(), dto.getPageSize());
        appLogVoPage.setTotal(appLogPage.getTotal());
        appLogVoPage.setRecords(appLogVOList);

        return ResponseWrap.<AppLogVO>instance().coverToPage(appLogVoPage, "获取数据成功！");
    }
}
