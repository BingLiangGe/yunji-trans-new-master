package cn.acheng1314.device.service.impl;

import acheng1314.cn.exceptions.NotFoundException;
import acheng1314.cn.exceptions.ValidFailedException;
import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.device.dto.AddAppTypeDTO;
import cn.acheng1314.device.dto.DelAppTypeDTO;
import cn.acheng1314.device.dto.PageAppTypeDTO;
import cn.acheng1314.device.dto.UpdateAppTypeDTO;
import cn.acheng1314.device.entity.AppLog;
import cn.acheng1314.device.entity.AppType;
import cn.acheng1314.device.entity.DeviceType;
import cn.acheng1314.device.enums.AppTypeEnum;
import cn.acheng1314.device.mapper.AppTypeMapper;
import cn.acheng1314.device.service.IAppLogService;
import cn.acheng1314.device.service.IAppTypeService;
import cn.acheng1314.device.service.IDeviceTypeService;
import cn.acheng1314.device.vo.AppTypeVO;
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
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * app类型服务
 *
 * @author cheng
 */
@Service
@Slf4j
public class AppTypeServiceImpl extends ServiceImpl<AppTypeMapper, AppType> implements IAppTypeService {

    @Autowired
    private IAppLogService appLogService;

    @Autowired
    private IDeviceTypeService deviceTypeService;

    @Override
    @SneakyThrows
    public ResponseWrap<Boolean> add(AddAppTypeDTO dto) {
        DeviceType deviceType = deviceTypeService.getById(dto.getDeviceType());
        if (null == deviceType) {
            throw new ValidFailedException("app更新绑定设备类型失败！");
        }
        AppType appType = JSONObject.parseObject(JSONObject.toJSONString(dto), AppType.class);
        try {
            if (save(appType)) {
                return ResponseWrap.<Boolean>instance().wrap(Boolean.TRUE, "创建app类型成功！");
            }
        } catch (Exception e) {
            log.info("设备服务 -> 添加app类型失败！错误：", e);
            throw new ValidFailedException("创建app类型失败，或有相同app类型！");
        }
        throw new ValidFailedException("创建app类型失败，或有相同app类型！");
    }

    @SneakyThrows
    @Override
    public ResponseWrap<Boolean> updateAppType(UpdateAppTypeDTO dto) {
        int count = appLogService.count(Wrappers.<AppLog>lambdaQuery().eq(AppLog::getAppTypeId, dto.getId()));
        if (count > 0) {
            throw new ValidFailedException("已添加app更新，请删除后重试！");
        }
        try {
            if (updateById(JSONObject.parseObject(JSONObject.toJSONString(dto), AppType.class))) {
                return ResponseWrap.<Boolean>instance().wrap(Boolean.TRUE, "修改app类型成功！");
            }
        } catch (Exception e) {
            log.info("设备服务 -> 修改app类型失败！错误：", e);
            throw new ValidFailedException("修改app类型失败，或有相同app类型！");
        }
        throw new ValidFailedException("修改app类型失败，或有相同app类型！");
    }

    @Override
    public ResponseWrap<PageVo<AppTypeVO>> getPage(PageAppTypeDTO dto) {
        IPage<AppType> appTypePage = page(new Page<>(dto.getPageNum(), dto.getPageSize()),
                Wrappers.<AppType>lambdaQuery()
                        .eq(StringUtils.isNotEmpty(dto.getName()), AppType::getName, dto.getName())
                        .eq(null != dto.getType(), AppType::getType, dto.getType())
                        .eq(null != dto.getDeviceType(), AppType::getDeviceType, dto.getDeviceType())
        );

        List<AppType> appTypes = null;
        if (CollectionUtils.isEmpty(appTypes = appTypePage.getRecords())) {
            return ResponseWrap.<AppTypeVO>instance()
                    .coverToPage(new Page<>(dto.getPageNum(), dto.getPageSize())
                            , "获取数据成功！");
        }

        //获取当前页的设备类型
        List<Integer> deviceTypeIds = appTypes.stream()
                .map(AppType::getDeviceType)
                .distinct()
                .collect(Collectors.toList());
        Map<Integer, DeviceType> deviceTypeMap = new HashMap<>();
        if (CollectionUtils.isNotEmpty(deviceTypeIds)) {
            List<DeviceType> deviceTypes = (List<DeviceType>) deviceTypeService.listByIds(deviceTypeIds);
            if (CollectionUtils.isNotEmpty(deviceTypes)) {
                for (DeviceType deviceType : deviceTypes) {
                    deviceTypeMap.put(deviceType.getId(), deviceType);
                }
            }
        }

        List<AppTypeVO> appTypeVos = appTypes.stream().map(appType -> {
            AppTypeVO appTypeVO = JSONObject.parseObject(JSONObject.toJSONString(appType), AppTypeVO.class);

            AppTypeEnum appTypeEnum = AppTypeEnum.getAppTypeByCode(appType.getType());

            appTypeVO.setTypeName(null != appTypeEnum ? appTypeEnum.getMsg() : null);
            if (CollectionUtils.isNotEmpty(deviceTypeMap) && null != deviceTypeMap.get(appType.getDeviceType())) {
                appTypeVO.setDeviceTypeName(deviceTypeMap.get(appType.getDeviceType()).getName());
            }
            return appTypeVO;
        }).collect(Collectors.toList());

        Page<AppTypeVO> appTypeVoPage = new Page<>(dto.getPageNum(), dto.getPageSize(), appTypePage.getTotal());
        appTypeVoPage.setRecords(appTypeVos);

        return ResponseWrap.<AppTypeVO>instance()
                .coverToPage(appTypeVoPage
                        , "获取数据成功！");
    }

    @SneakyThrows
    @Override
    public ResponseWrap<Boolean> delById(DelAppTypeDTO dto) {
        int count = appLogService.count(Wrappers.<AppLog>lambdaQuery().eq(AppLog::getAppTypeId, dto.getId()));
        if (count > 0) {
            throw new ValidFailedException("删除失败，有配置app升级，禁止删除！");
        }
        try {
            if (removeById(dto.getId())) {
                return ResponseWrap.<Boolean>instance().wrap(Boolean.TRUE, "删除app类型成功！");
            }
        } catch (Exception e) {
            log.info("设备服务 -> 删除app类型失败！错误：", e);
        }
        throw new ValidFailedException("删除app类型失败，或app类型已删除！");
    }

    @SneakyThrows
    @Override
    public List<AppType> getByDeviceType(Integer deviceTypeId) {
        List<AppType> appTypes = this.list(Wrappers.<AppType>lambdaQuery().eq(AppType::getDeviceType, deviceTypeId));
        if (CollectionUtils.isEmpty(appTypes)) {
            throw new NotFoundException("该设备app暂无备案！");
        }
        Boolean isMini = Boolean.FALSE;
        for (AppType appType : appTypes) {
            //有拆分包，去除完整包
            if (AppTypeEnum.miniPackage.getCode().equals(appType.getType())) {
                isMini = Boolean.TRUE;
                break;
            }
        }
        //如果存在拆分包去除老旧完整包
        if (isMini) {
            appTypes = appTypes.stream().filter(
                    appType -> AppTypeEnum.miniPackage.getCode().equals(appType.getType())
            ).collect(Collectors.toList());
        }
        return appTypes;
    }
}
