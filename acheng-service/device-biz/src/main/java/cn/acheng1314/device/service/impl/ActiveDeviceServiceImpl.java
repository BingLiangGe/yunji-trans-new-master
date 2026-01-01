package cn.acheng1314.device.service.impl;

import acheng1314.cn.exceptions.NotFoundException;
import acheng1314.cn.exceptions.ValidFailedException;
import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import acheng1314.cn.util.Assert;
import acheng1314.cn.util.IpAddressUtil;
import acheng1314.cn.util.okhttp.HttpMethod;
import acheng1314.cn.util.okhttp.OkUtil;
import cn.acheng1314.device.dto.*;
import cn.acheng1314.device.entity.ActiveDevice;
import cn.acheng1314.device.entity.Device;
import cn.acheng1314.device.entity.DeviceType;
import cn.acheng1314.device.mapper.ActiveDeviceMapper;
import cn.acheng1314.device.service.IActiveDeviceService;
import cn.acheng1314.device.service.IDeviceLogService;
import cn.acheng1314.device.service.IDeviceService;
import cn.acheng1314.device.service.IDeviceTypeService;
import cn.acheng1314.device.vo.ActiveDeviceVO;
import cn.acheng1314.region.dto.RegionListDTO;
import cn.acheng1314.region.entity.Region;
import cn.acheng1314.region.feign.RemoteRegionApi;
import cn.acheng1314.trans.dto.TransIpRecordAddDTO;
import cn.acheng1314.trans.enums.IpRecordTypeEnum;
import cn.acheng1314.trans.feign.RemoteTransIpRecordApi;
import cn.acheng1314.user.dto.UserListByIdsDTO;
import cn.acheng1314.user.dto.UserQueryDTO;
import cn.acheng1314.user.entity.User;
import cn.acheng1314.user.feign.RemoteUserApi;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import javax.servlet.http.HttpServletRequest;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;


/**
 * 已激活设备，用户设备
 */
@Service("activeDeviceService")
@Slf4j
public class ActiveDeviceServiceImpl extends ServiceImpl<ActiveDeviceMapper, ActiveDevice> implements IActiveDeviceService {


    @Autowired
    private IDeviceService deviceService;

    @Autowired
    private RemoteUserApi remoteUserApi;

    @Autowired
    private RemoteRegionApi remoteRegionApi;

    @Autowired
    private IDeviceTypeService deviceTypeService;

    @Autowired
    private IDeviceLogService deviceLogService;

//    @Autowired
//    private RemoteTransIpRecordApi remoteTransIpRecordApi;

    @Value("${spring.profiles.active}")
    private String profiles;

    @SneakyThrows
    @Override
    public Boolean activeDevice(DoDeviceActiveDTO dto, Device device) {

        DeviceType deviceType = deviceTypeService.getById(device.getDeviceTypeId());

        //如果该机器需要通过测试环境才允许上生产，则校验秘钥是否与测试环境的秘钥相匹配
        if (Boolean.TRUE.equals(deviceType.getIsTest())) isTest(device, dto);

        ActiveDevice one = getOne(Wrappers.<ActiveDevice>lambdaQuery().eq(ActiveDevice::getDeviceTag, dto.getDeviceTag()));
        //如果激活记录存在，并且有保存秘钥，则直接返回激活成功
        if (null != one && StringUtils.isNotBlank(device.getSecretKey())) return Boolean.TRUE;
        //如果已经激活，但是没有保存秘钥，则保存秘钥后返回激活成功
        try {
            deviceService.update(Wrappers.<Device>lambdaUpdate()
                    .set(Device::getActiveStatus, Boolean.TRUE)
                    .set(Device::getSecretKey, dto.getDeviceSecretKey())
                    .set(Device::getActivityTime, LocalDateTime.now())
                    .eq(Device::getTag, dto.getDeviceTag())
            );
            if (null == one) {
                //激活设备的落库
                ActiveDevice activeDevice = new ActiveDevice();
                activeDevice.setDeviceTag(dto.getDeviceTag());
                save(activeDevice);
            }
            return Boolean.TRUE;
        } catch (Exception e) {
            log.info("设备中心 -> 激活设备失败！", e);
            throw new ValidFailedException("激活设备失败，其他错误！");
        }
    }

    /**
     * 如果该机器需要通过测试环境才允许上生产，则校验秘钥是否与测试环境的秘钥相匹配
     *
     * @param device
     * @param dto
     */
    private void isTest(Device device, DoDeviceActiveDTO dto) {
        //如果是发布生产
        if ("prod".equals(profiles)) {
            //访问测试环境获得机器信息
            String deviceResponse = OkUtil.instance("testhktransdevice.yunjivip.cn/device/getDeviceByTag")
                    .params("deviceTag", dto.getDeviceTag())
                    .method(HttpMethod.POST)
                    .jsonPost()
                    .execute();
            JSONObject jsonObject = JSON.parseObject(deviceResponse);
            String deviceJson = jsonObject.getString("data");
            //如果不存在测试记录，无法激活
            Assert.check(StringUtils.isBlank(deviceJson), "该机器不存在，机器编号非法");
            //如果测试环境最后一次记录的秘钥，与当前传输的秘钥不匹配，无法激活
            Device testDevice = JSON.parseObject(deviceJson, Device.class);
            Assert.check(StringUtils.isBlank(testDevice.getSecretKey()) && !testDevice.getSecretKey().equals(dto.getDeviceSecretKey()), "该机器未经过测试或激活秘钥不匹配");
        } else {
            //测试环境，秘钥不匹配，无法激活
            Assert.check(StringUtils.isNotBlank(device.getSecretKey()) && !device.getSecretKey().equals(dto.getDeviceSecretKey()), "秘钥不匹配无法激活");
        }
    }

    @SneakyThrows
    @Override
    public Boolean bind(DeviceUserDTO dto) {
        ResponseWrap<User> userQuery = remoteUserApi.getUserById(new UserQueryDTO(dto.getUserId()));
        if (HttpStatus.OK.value() != userQuery.getCode()) {
            throw new NotFoundException("绑定设备失败，未找到对应用户！");
        }

        //首先满足设备表
        Device device = deviceService.getOne(Wrappers.<Device>lambdaQuery().eq(Device::getTag, dto.getDeviceTag()));
        //找到设备，就进行
        if (null == device) {
            throw new NotFoundException("绑定设备失败，未找到对应设备！");
        }

        //设备存在，检查是否为已绑定
        ActiveDevice activeDevice = getOne(
                Wrappers.<ActiveDevice>lambdaQuery().eq(ActiveDevice::getDeviceTag, dto.getDeviceTag())
        );

        if (null == activeDevice) {
            throw new ValidFailedException("绑定设备失败，设备未激活！");
        }

        if (null != activeDevice.getUserId() && activeDevice.getUserId() > 0) {
            throw new ValidFailedException("绑定设备失败，设备已绑定！");
        }

        try {

            return update(
                    Wrappers.<ActiveDevice>lambdaUpdate()
                            .set(ActiveDevice::getUserId, dto.getUserId())
                            .eq(ActiveDevice::getDeviceTag, dto.getDeviceTag())
            );
        } catch (Exception e) {
            log.info("设备中心 -> 绑定设备失败，设备未激活！");
            throw new ValidFailedException("绑定设备失败，设备未激活！");
        }
    }

    @SneakyThrows
    @Override
    public Boolean unbind(DeviceUserDTO dto) {
        ResponseWrap<User> userQuery = remoteUserApi.getUserById(new UserQueryDTO(dto.getUserId()));
        if (HttpStatus.OK.value() != userQuery.getCode()) {
            throw new NotFoundException("解绑设备失败，未找到对应用户！");
        }

        //首先满足设备表
        Device device = deviceService.getOne(Wrappers.<Device>lambdaQuery().eq(Device::getTag, dto.getDeviceTag()));
        //找到设备，就进行
        if (null == device) {
            throw new NotFoundException("解绑设备失败，未找到对应设备！");
        }
        //设备存在，检查是否为已绑定
        ActiveDevice activeDevice = getOne(
                Wrappers.<ActiveDevice>lambdaQuery()
                        .eq(ActiveDevice::getDeviceTag, dto.getDeviceTag())
                        .eq(ActiveDevice::getUserId, dto.getUserId())
        );

        if (null == activeDevice) {
            throw new ValidFailedException("解绑设备失败，用户未绑定该设备！");
        }
        try {
            return update(
                    Wrappers.<ActiveDevice>lambdaUpdate()
                            .set(ActiveDevice::getUserId, null)
                            .eq(ActiveDevice::getDeviceTag, dto.getDeviceTag())
            );
        } catch (Exception e) {
            log.info("设备中心 -> 解绑设备失败，未知错误！");
            throw new ValidFailedException("解绑设备失败，未知错误！");
        }
    }

    @Override
    public ResponseWrap<PageVo<ActiveDeviceVO>> pageActiveDevice(ActiveDevicePageDTO dto) {
        if (StringUtils.isNotBlank(dto.getMobile()) && null == dto.getUserId()) {
            ResponseWrap<User> userResult = remoteUserApi.getUserByMobile(new UserQueryDTO(dto.getMobile()));
            if (HttpStatus.OK.value() != userResult.getCode()) {
                return ResponseWrap.<ActiveDeviceVO>instance().coverToPage(new Page<>(dto.getPageNum(), dto.getPageSize()), "获取激活设备列表成功！");
            }
            dto.setUserId(userResult.getData().getId());
        }

        IPage<ActiveDeviceVO> result = baseMapper.selectActiveDevicePage(new Page<>(dto.getPageNum(), dto.getPageSize()), dto);
        List<ActiveDeviceVO> records = result.getRecords();
        if (CollectionUtils.isEmpty(records)) {
            return ResponseWrap.<ActiveDeviceVO>instance().coverToPage(result, "获取激活设备列表成功！");
        }

        //先获取用户数据过来，然后注入用户数据
        List<Long> userIds = records.stream().map(ActiveDeviceVO::getUserId).distinct().collect(Collectors.toList());

        //获取用户数据成功
        ResponseWrap<List<User>> userWrap = remoteUserApi.listUserByIds(new UserListByIdsDTO(userIds));
        Map<Long, User> userMap = new HashMap<>();
        if (HttpStatus.OK.value() == userWrap.getCode()) {
            List<User> data = userWrap.getData();
            data.forEach(user -> {
                userMap.put(user.getId(), user);
            });
        }

        //获取渠道数据
        List<Integer> regionIds = records.stream().map(ActiveDeviceVO::getRegionId).distinct().collect(Collectors.toList());

        ResponseWrap<List<Region>> regionWrap = remoteRegionApi.list(new RegionListDTO(regionIds));
        Map<Integer, Region> regionMap = new HashMap<>();
        if (HttpStatus.OK.value() == regionWrap.getCode()) {
            List<Region> data = regionWrap.getData();
            data.forEach(region -> {
                regionMap.put(region.getId(), region);
            });
        }

        List<Integer> deviceTypes = records.stream().map(ActiveDeviceVO::getDeviceTypeId).distinct().collect(Collectors.toList());
        List<DeviceType> typeList = deviceTypeService.list(Wrappers.<DeviceType>lambdaQuery().in(DeviceType::getId, deviceTypes));

        Map<Integer, DeviceType> typeMap = new HashMap<>();
        if (CollectionUtils.isNotEmpty(typeList)) {
            for (DeviceType deviceType : typeList) {
                typeMap.put(deviceType.getId(), deviceType);
            }
        }

        List<ActiveDeviceVO> deviceVOList = records.stream().peek(activeDeviceVO -> {
            if (null != userMap.get(activeDeviceVO.getUserId())) {
                activeDeviceVO.setMobile(userMap.get(activeDeviceVO.getUserId()).getMobile());
            }
            if (null != regionMap.get(activeDeviceVO.getRegionId())) {
                activeDeviceVO.setRegionName(regionMap.get(activeDeviceVO.getRegionId()).getName());
            }
            if (CollectionUtils.isNotEmpty(typeMap) && null != typeMap.get(activeDeviceVO.getDeviceTypeId())) {
                activeDeviceVO.setDeviceTypeName(typeMap.get(activeDeviceVO.getDeviceTypeId()).getName());
            }
        }).collect(Collectors.toList());
        //重新填充分页数据
        result.setRecords(deviceVOList);
        return ResponseWrap.<ActiveDeviceVO>instance().coverToPage(result, "获取激活设备列表成功！");
    }

    @Override
    public ResponseWrap<Boolean> changeRegion(ActiveDeviceRegionDTO dto) {
        return deviceService.changeRegionByTag(dto);
    }

    @Override
    public ResponseWrap<Boolean> changeUse(ActiveDeviceUseDTO dto) {
        Device device = deviceService.getOne(Wrappers.<Device>lambdaQuery().eq(Device::getTag, dto.getDeviceTag()));
        if (null == device) {
            return ResponseWrap.<Boolean>instance().initHttpCode(HttpStatus.BAD_REQUEST, "设备不存在，请检查！");
        }

        ActiveDevice activeDevice = this.getOne(Wrappers.<ActiveDevice>lambdaQuery().eq(ActiveDevice::getDeviceTag, dto.getDeviceTag()));
        if (null == activeDevice) {
            return ResponseWrap.<Boolean>instance().initHttpCode(HttpStatus.BAD_REQUEST, "设备未激活，请检查！");
        }

        try {
            boolean update = this.update(
                    Wrappers.<ActiveDevice>lambdaUpdate()
                            .eq(ActiveDevice::getDeviceTag, dto.getDeviceTag())
                            .set(ActiveDevice::getCanUse, dto.getCanUse())
            );
            if (!update) {
                throw new Exception("更新激活设备使用状态异常！");
            }

        } catch (Exception e) {
            log.info("设备中心 -> 更新激活设备使用状态异常！");
            return ResponseWrap.<Boolean>instance().initHttpCode(HttpStatus.BAD_REQUEST, "设备使用状态更新失败！");
        }
        return ResponseWrap.<Boolean>instance().wrap(true, "设备使用状态更新成功！");
    }

    @SneakyThrows
    @Override
    public ActiveDevice getDeviceByTag(GetDeviceByTagDTO dto) {
        Device device = deviceService.getOne(Wrappers.<Device>lambdaQuery().eq(Device::getTag, dto.getDeviceTag()));
        if (null == device) {
            throw new NotFoundException("未找到该设备！");
        }
        if (!Boolean.TRUE.equals(device.getActiveStatus())) {
            throw new ValidFailedException("该设备未激活！");
        }

        ActiveDevice activeDevice = getOne(Wrappers.<ActiveDevice>lambdaQuery().eq(ActiveDevice::getDeviceTag, dto.getDeviceTag()));
        if (null == activeDevice) {
            throw new ValidFailedException("该设备未激活！");
        }
        if (!Boolean.TRUE.equals(activeDevice.getCanUse())) {
            throw new ValidFailedException("该设备被禁用！");
        }
        return activeDevice;
    }

    @Override
    public ResponseWrap changeDeviceUseAndAddLog(ActiveDevice activeDevice) {
        this.updateById(activeDevice);
        AddDeviceLogDTO deviceLogDTO = new AddDeviceLogDTO();
        deviceLogDTO.setDeviceTag(activeDevice.getDeviceTag());
        deviceLogDTO.setIsLock(true);
        return deviceLogService.add(deviceLogDTO);
    }

    @Async
    @Override
    public void activeIpRecord(String deviceTag, HttpServletRequest request) {
//        //添加到ip记录表
//        remoteTransIpRecordApi.add(TransIpRecordAddDTO.builder()
//                .ip(IpAddressUtil.getIpAddress(request))
//                .type(IpRecordTypeEnum.ACTIVITY.getType())
//                .needAddOnline(false)
//                .deviceTag(deviceTag).build());
    }
}
