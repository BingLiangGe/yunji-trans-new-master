package cn.acheng1314.device.service.impl;

import acheng1314.cn.exceptions.ValidFailedException;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.data.utils.DistributedRedisLock;
import cn.acheng1314.device.constant.RedisCacheConstant;
import cn.acheng1314.device.dto.*;
import cn.acheng1314.device.entity.*;
import cn.acheng1314.device.enums.DeviceBindingStatusEnum;
import cn.acheng1314.device.feign.RemoteDeviceTypeApi;
import cn.acheng1314.device.mapper.CloudManagerDeviceMatchMapper;
import cn.acheng1314.device.service.*;
import cn.acheng1314.device.vo.CloudManagerDeviceVO;
import cn.acheng1314.device.vo.DeviceListByRegionVO;
import cn.acheng1314.device.vo.DeviceListVO;
import cn.acheng1314.rabbitmq.constants.QueueConstants;
import cn.acheng1314.region.dto.GetRegionDTO;
import cn.acheng1314.region.entity.Region;
import cn.acheng1314.region.feign.RemoteRegionApi;
import cn.acheng1314.trans.dto.TransWSRelatedOnlineDTO;
import cn.acheng1314.trans.dto.VipUserQueryByRegionDTO;
import cn.acheng1314.trans.dto.WSBindingQueryDTO;
import cn.acheng1314.trans.dto.ws.BaseModel;
import cn.acheng1314.trans.entity.TransVipUserInfo;
import cn.acheng1314.trans.entity.WebSocketBinding;
import cn.acheng1314.trans.enums.WebSocketServerEnum;
import cn.acheng1314.trans.feign.RemoteTransWSRelatedApi;
import cn.acheng1314.trans.feign.RemoteVipUserInfoApi;
import cn.acheng1314.trans.feign.RemoteWSBindingApi;
import cn.acheng1314.user.dto.CloudManagerUserDTO;
import cn.acheng1314.user.entity.CloudManagerUser;
import cn.acheng1314.user.feign.RemoteCloudManagerUserApi;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Slf4j
@Service("cloudManagerDeviceMatchService")
public class CloudManagerDeviceMatchServiceImpl extends ServiceImpl<CloudManagerDeviceMatchMapper, CloudManagerDeviceMatch> implements ICloudManagerDeviceMatchService {

    @Autowired
    private IDeviceTypeService deviceTypeService;

    @Autowired
    private RemoteDeviceTypeApi remoteDeviceTypeApi;

    @Autowired
    private RemoteTransWSRelatedApi remoteTransWSRelatedApi;

    @Autowired
    private RemoteCloudManagerUserApi remoteCloudManagerUserApi;

    @Autowired
    private RabbitTemplate rabbitTemplate;

    @Autowired
    private RemoteWSBindingApi remoteWSBindingApi;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @Autowired
    private DistributedRedisLock lock;

    @Autowired
    private IDeviceService deviceService;

    @Autowired
    private RemoteRegionApi remoteRegionApi;

    @Autowired
    private RemoteVipUserInfoApi remoteVipUserInfoApi;

    @Autowired
    private IQaDeviceService qaDeviceService;

    @Autowired
    private ICloudManagerMatchLogService cloudManagerMatchLogService;

    @SneakyThrows
    @Override
    public CloudManagerDeviceVO matchUser(CloudManagerDeviceMatchDTO dto) {

        //校验ic是否为空
        if (StringUtils.isEmpty(dto.getIc())) {
            throw new ValidFailedException("ic不能为空");
        }

        CloudManagerUserDTO cloudManagerUserDTO = new CloudManagerUserDTO();
        cloudManagerUserDTO.setUserAccount(dto.getUserAccount());
        ResponseWrap<CloudManagerUser> userAccountResponse = remoteCloudManagerUserApi.getByUserAccount(cloudManagerUserDTO);
        if (!Objects.equals(userAccountResponse.getCode(), HttpStatus.OK.value())) {
            throw new ValidFailedException("账户不存在");
        }

        //如果根据tag查询不到设备信息，再通过ic去查询一次
        Device device = deviceService.getOne(Wrappers.<Device>lambdaQuery().eq(Device::getTag, dto.getDeviceTag()));
        if (null == device) {
            device = deviceService.getOne(Wrappers.<Device>lambdaQuery().eq(Device::getTag, dto.getIc()));
        }
        if (null == device){
            device = deviceService.getOne(Wrappers.<Device>lambdaQuery().eq(Device::getTag, dto.getBle()));
        }
        if (null == device) {
            throw new ValidFailedException("设备信息有误");
        }

        CloudManagerUser managerUser = userAccountResponse.getData();
        if (null == managerUser) {
            throw new ValidFailedException("账户不存在");
        }
        boolean acquire = lock.acquire(RedisCacheConstant.DEVICE_BINDING_LOCK_CACHE + managerUser.getUserAccount());
        if (!acquire) {
            throw new ValidFailedException("请勿重复点击");
        }

        DoDeviceTypeDTO doDeviceTypeDTO = new DoDeviceTypeDTO();
        doDeviceTypeDTO.setDeviceTag(device.getTag());
        DeviceType deviceTypeByTag = deviceTypeService.getDeviceTypeByTag(doDeviceTypeDTO).getData();
        if (null == deviceTypeByTag) {
            lock.release(RedisCacheConstant.DEVICE_BINDING_LOCK_CACHE + managerUser.getUserAccount());
            throw new ValidFailedException("类型不存在");
        }

        CloudManagerDeviceMatch deviceMatch = this.getOne(Wrappers.<CloudManagerDeviceMatch>lambdaQuery().eq(CloudManagerDeviceMatch::getDeviceTag, device.getTag()));
        if (deviceMatch != null && deviceMatch.getManagerUserAccount().equals(dto.getUserAccount())) {
            CloudManagerDeviceVO cloudManagerDeviceVO = new CloudManagerDeviceVO();
            cloudManagerDeviceVO.setId(deviceMatch.getId());
            cloudManagerDeviceVO.setDefaultStatus(deviceMatch.getDefaultStatus());
            cloudManagerDeviceVO.setDeviceTag(deviceMatch.getDeviceTag());
            cloudManagerDeviceVO.setDeviceImg(deviceTypeByTag.getImgUrl());
            cloudManagerDeviceVO.setDeviceTypeCode(deviceTypeByTag.getCode());
            cloudManagerDeviceVO.setTypeName(deviceMatch.getDeviceName());
            cloudManagerDeviceVO.setRegionId(device.getRegionId());
            cloudManagerDeviceVO.setMacBle(deviceMatch.getMacBle());
            cloudManagerDeviceVO.setMacBluetooth(deviceMatch.getMacBluetooth());
            cloudManagerDeviceVO.setIc(deviceMatch.getIc());
            lock.release(RedisCacheConstant.DEVICE_BINDING_LOCK_CACHE + managerUser.getUserAccount());
            return cloudManagerDeviceVO;
        }

        //如果设备已绑定并且需要先解绑再绑定
        if (deviceMatch != null && deviceTypeByTag.getNeedBind()) {
            lock.release(RedisCacheConstant.DEVICE_BINDING_LOCK_CACHE + managerUser.getUserAccount());
            throw new ValidFailedException("该设备已经绑定");
        }

        //如果不为空，需要检查是否为默认设备，如果是默认设备则改为最近绑定设备为默认设备
        if (deviceMatch != null && deviceMatch.getDefaultStatus()) {
            List<CloudManagerDeviceMatch> list = list(Wrappers.<CloudManagerDeviceMatch>lambdaQuery()
                    .eq(CloudManagerDeviceMatch::getManagerUserId, deviceMatch.getManagerUserId())
                    .ne(CloudManagerDeviceMatch::getDeviceTag, deviceMatch.getDeviceTag())
                    .orderByDesc(CloudManagerDeviceMatch::getCreateTime));

            if (CollectionUtils.isNotEmpty(list)) {
                update(Wrappers.<CloudManagerDeviceMatch>lambdaUpdate()
                        .set(CloudManagerDeviceMatch::getDefaultStatus, Boolean.TRUE)
                        .eq(CloudManagerDeviceMatch::getDeviceTag, list.get(0).getDeviceTag()));
            }
        }
        this.remove(Wrappers.<CloudManagerDeviceMatch>lambdaQuery().eq(CloudManagerDeviceMatch::getDeviceTag, device.getTag()));

        String deviceName;
        if (StringUtils.isEmpty(dto.getDeviceName())) {
            deviceName = deviceTypeByTag.getName();
        } else {
            deviceName = dto.getDeviceName();
        }

        CloudManagerDeviceMatch build = CloudManagerDeviceMatch
                .builder()
                .managerUserId(managerUser.getId())
                .deviceTag(device.getTag())
                .deviceName(deviceName)
                .managerUserAccount(dto.getUserAccount())
                .macBluetooth(dto.getMacBluetooth())
                .macBle(dto.getMacBle())
                .bt(dto.getBt())
                .ic(dto.getIc())
                .build();

        //如果该账号无设备，新加的设备为默认设备
        List<CloudManagerDeviceMatch> list = this.list(Wrappers.<CloudManagerDeviceMatch>lambdaQuery().eq(CloudManagerDeviceMatch::getManagerUserAccount, dto.getUserAccount()));
        if (CollectionUtils.isEmpty(list)) {
            build.setDefaultStatus(Boolean.TRUE);
        }

        //推送MQ
        if (dto.isNeedPush()) {
            pushMQ(userAccountResponse.getData(), dto, DeviceBindingStatusEnum.SUCCESS.getStatus(), WebSocketServerEnum.binding);
        }
        this.save(build);
        lock.release(RedisCacheConstant.DEVICE_BINDING_LOCK_CACHE + managerUser.getUserAccount());

        //保存日志
        if (StringUtils.isNotEmpty(dto.getIc())) {
            CloudManagerMatchLog matchLog = new CloudManagerMatchLog();
            matchLog.setBle(dto.getBle());
            matchLog.setIc(dto.getIc());
            matchLog.setBt(dto.getBt());
            matchLog.setDeviceNickName(deviceName);
            matchLog.setDeviceTypeName(deviceTypeByTag.getName());
            matchLog.setPhone(managerUser.getUserAccount());
            matchLog.setUsername(managerUser.getUsername());
            matchLog.setUserId(managerUser.getId());
            cloudManagerMatchLogService.save(matchLog);
        }

        CloudManagerDeviceVO cloudManagerDeviceVO = new CloudManagerDeviceVO();
        cloudManagerDeviceVO.setId(build.getId());
        cloudManagerDeviceVO.setDefaultStatus(build.getDefaultStatus());
        cloudManagerDeviceVO.setDeviceTag(build.getDeviceTag());
        cloudManagerDeviceVO.setDeviceImg(deviceTypeByTag.getImgUrl());
        cloudManagerDeviceVO.setDeviceTypeCode(deviceTypeByTag.getCode());
        cloudManagerDeviceVO.setTypeName(build.getDeviceName());
        cloudManagerDeviceVO.setRegionId(device.getRegionId());
        cloudManagerDeviceVO.setMacBluetooth(build.getMacBluetooth());
        cloudManagerDeviceVO.setMacBle(build.getMacBle());
        return cloudManagerDeviceVO;
    }

    @Transactional
    @Override
    public boolean cancelMatchUser(CloudManagerDeviceMatchDTO dto) throws ValidFailedException {
        CloudManagerDeviceMatch deviceMatch = this.getOne(Wrappers.<CloudManagerDeviceMatch>lambdaQuery().eq(CloudManagerDeviceMatch::getDeviceTag, dto.getDeviceTag()));
        if (null == deviceMatch) {
            throw new ValidFailedException("设备不存在");
        }
        if (!deviceMatch.getManagerUserAccount().equals(dto.getUserAccount())) {
            throw new ValidFailedException("设备不属于该账号");
        }
        this.removeById(deviceMatch.getId());

        List<CloudManagerDeviceMatch> list = this.list(Wrappers.<CloudManagerDeviceMatch>lambdaQuery()
                .eq(CloudManagerDeviceMatch::getManagerUserAccount, dto.getUserAccount())
                .orderByDesc(CloudManagerDeviceMatch::getCreateTime));
        //移除设备后，默认选择最近添加的一条为默认设备
        if (deviceMatch.getDefaultStatus() && CollectionUtils.isNotEmpty(list)) {
            deviceMatch = list.get(0);
            this.update(Wrappers.<CloudManagerDeviceMatch>lambdaUpdate()
                    .set(CloudManagerDeviceMatch::getDefaultStatus, Boolean.TRUE)
                    .eq(CloudManagerDeviceMatch::getId, deviceMatch.getId()));
        }
        if (dto.isNeedPush()) {
            CloudManagerUserDTO cloudManagerUserDTO = new CloudManagerUserDTO();
            cloudManagerUserDTO.setUserAccount(dto.getUserAccount());
            ResponseWrap<CloudManagerUser> userAccountResponse = remoteCloudManagerUserApi.getByUserAccount(cloudManagerUserDTO);
            pushMQ(userAccountResponse.getData(), dto, DeviceBindingStatusEnum.UN_BINDING.getStatus(), WebSocketServerEnum.unbinding);
        }
        return true;
    }

    @Transactional
    @Override
    public void changeDefault(CloudManagerDeviceMatchDTO dto) {
        CloudManagerDeviceMatch one = getOne(Wrappers.<CloudManagerDeviceMatch>lambdaQuery().eq(CloudManagerDeviceMatch::getDeviceTag, dto.getDeviceTag()));
        if (null == one) {
            return;
        }
        if (one.getDefaultStatus()) {
            return;
        }
        //将原来设备取消默认
        update(Wrappers.<CloudManagerDeviceMatch>lambdaUpdate()
                .set(CloudManagerDeviceMatch::getDefaultStatus, Boolean.FALSE)
                .eq(CloudManagerDeviceMatch::getManagerUserAccount, dto.getUserAccount())
                .eq(CloudManagerDeviceMatch::getDefaultStatus, Boolean.TRUE)
                .ne(CloudManagerDeviceMatch::getDeviceTag, dto.getDeviceTag()));
        //新设备设置为默认
        update(Wrappers.<CloudManagerDeviceMatch>lambdaUpdate()
                .set(CloudManagerDeviceMatch::getDefaultStatus, Boolean.TRUE)
                .eq(CloudManagerDeviceMatch::getDeviceTag, dto.getDeviceTag()));
    }

    @Override
    public List<CloudManagerDeviceVO> queryList(CloudManagerDeviceQueryDTO dto) {
        List<CloudManagerDeviceMatch> list = this.list(Wrappers.<CloudManagerDeviceMatch>lambdaQuery()
                .eq(CloudManagerDeviceMatch::getManagerUserAccount, dto.getUserAccount())
                .orderByDesc(CloudManagerDeviceMatch::getDefaultStatus));
        List<CloudManagerDeviceVO> result = new ArrayList<>();
        TransWSRelatedOnlineDTO transWSRelatedOnlineDTO = new TransWSRelatedOnlineDTO();
        CloudManagerDeviceVO cloudManagerDeviceVO;
        if (CollectionUtils.isEmpty(list)) {
            return result;
        }
        Device device;
        for (CloudManagerDeviceMatch deviceMatch : list) {
            cloudManagerDeviceVO = new CloudManagerDeviceVO();
            cloudManagerDeviceVO.setId(deviceMatch.getId());
            cloudManagerDeviceVO.setDefaultStatus(deviceMatch.getDefaultStatus());
            cloudManagerDeviceVO.setDeviceTag(deviceMatch.getDeviceTag());
            cloudManagerDeviceVO.setBt(deviceMatch.getBt());
            cloudManagerDeviceVO.setIc(deviceMatch.getIc());
            //添加设备名称
            ResponseWrap<DeviceType> deviceTypeByTag = remoteDeviceTypeApi.getDeviceTypeByTag(DoDeviceTypeDTO.builder().deviceTag(deviceMatch.getDeviceTag()).build());
            if (deviceTypeByTag.getCode().equals(HttpStatus.OK.value())) {
//                cloudManagerDeviceVO.setTypeName(deviceTypeByTag.getData().getName());
                cloudManagerDeviceVO.setDeviceImg(deviceTypeByTag.getData().getImgUrl());
                cloudManagerDeviceVO.setDeviceTypeCode(deviceTypeByTag.getData().getCode());
            }
            cloudManagerDeviceVO.setTypeName(deviceMatch.getDeviceName());
            transWSRelatedOnlineDTO.setDeviceTag(deviceMatch.getDeviceTag());
            ResponseWrap<Boolean> checkOnlineResponse = remoteTransWSRelatedApi.checkOnline(transWSRelatedOnlineDTO);
//            检查设备在线状态
            if (Objects.equals(checkOnlineResponse.getCode(), HttpStatus.OK.value())) {
                cloudManagerDeviceVO.setOnlineStatus(checkOnlineResponse.getData());
            }
//            Object onlineStatus = redisTemplate.opsForHash().get(RedisPrefixKey.DEVICE_WS_ONLINE_STATUS, deviceMatch.getDeviceTag());
//            if (onlineStatus != null) {
//                cloudManagerDeviceVO.setOnlineStatus(Boolean.TRUE);
//            } else {
//                cloudManagerDeviceVO.setOnlineStatus(Boolean.FALSE);
//            }
            device = deviceService.getOne(Wrappers.<Device>lambdaQuery().eq(Device::getTag, deviceMatch.getDeviceTag()));
            if (null == device) {
                continue;
            }
            cloudManagerDeviceVO.setRegionId(device.getRegionId());
            cloudManagerDeviceVO.setMacBle(deviceMatch.getMacBle());
            cloudManagerDeviceVO.setMacBluetooth(deviceMatch.getMacBluetooth());

            List<QaDevice> qaDevices = qaDeviceService.list(Wrappers.<QaDevice>lambdaQuery().eq(QaDevice::getBle, deviceMatch.getDeviceTag()).orderByDesc(QaDevice::getTestCreateTime));
            if (CollectionUtils.isNotEmpty(qaDevices) && StringUtils.isEmpty(deviceMatch.getIc())) {
                cloudManagerDeviceVO.setIc(qaDevices.get(0).getIc());
            }
            result.add(cloudManagerDeviceVO);
        }
        return result;
    }

    @Override
    public CloudManagerMatchUserDTO getUserByDeviceTag(String deviceTag) throws ValidFailedException {
        CloudManagerDeviceMatch deviceMatch = this.getOne(Wrappers.<CloudManagerDeviceMatch>lambdaQuery().eq(CloudManagerDeviceMatch::getDeviceTag, deviceTag));
        if (null == deviceMatch) {
            return new CloudManagerMatchUserDTO();
        }
        CloudManagerUserDTO cloudManagerUserDTO = new CloudManagerUserDTO();
        cloudManagerUserDTO.setUserAccount(deviceMatch.getManagerUserAccount());
        ResponseWrap<CloudManagerUser> accountResponse = remoteCloudManagerUserApi.getByUserAccount(cloudManagerUserDTO);

        //如果设备未绑定，直接返回
        if (!Objects.equals(accountResponse.getCode(), HttpStatus.OK.value())) {
            return new CloudManagerMatchUserDTO();
        }
        CloudManagerUser user = accountResponse.getData();

        return CloudManagerMatchUserDTO
                .builder()
                .imgUrl(user.getHeadImgUrl())
                .mobile(user.getUserAccount())
                .username(user.getUsername())
                .userId(user.getId())
                .hasMatch(true)
                .build();
    }

    @Override
    public void updateByUserAccount(CloudManagerDeviceMatchUpdateDTO dto) {
        this.update(Wrappers.<CloudManagerDeviceMatch>lambdaUpdate()
                .set(CloudManagerDeviceMatch::getManagerUserAccount, dto.getNewUserAccount())
                .eq(CloudManagerDeviceMatch::getManagerUserAccount, dto.getOldUserAccount()));
    }

    @Override
    public List<DeviceListByRegionVO> queryListByRegion(String userId) {
        List<CloudManagerDeviceMatch> matchDevices = list(Wrappers.<CloudManagerDeviceMatch>lambdaQuery().eq(CloudManagerDeviceMatch::getManagerUserId, userId));
        if (CollectionUtils.isEmpty(matchDevices)) {
            return null;
        }
        List<String> deviceTags = matchDevices.stream().map(CloudManagerDeviceMatch::getDeviceTag).collect(Collectors.toList());
        Map<String, String> deviceNickName = matchDevices.stream().collect(Collectors.toMap(CloudManagerDeviceMatch::getDeviceTag, CloudManagerDeviceMatch::getDeviceName));
        List<Device> devices = deviceService.list(Wrappers.<Device>lambdaQuery().in(Device::getTag, deviceTags).orderByDesc(Device::getCreateTime));
        Map<Integer, List<Device>> deviceMap = devices.stream().collect(Collectors.groupingBy(Device::getRegionId));
        if (CollectionUtils.isEmpty(deviceMap)) {
            return null;
        }

        List<DeviceType> list = deviceTypeService.list();
        Map<Integer, DeviceType> typeName = list.stream().collect(Collectors.toMap(DeviceType::getId, type -> type));

        List<DeviceListByRegionVO> result = new ArrayList<>();
        deviceMap.keySet().forEach(key -> {
            DeviceListByRegionVO vo = new DeviceListByRegionVO();
            List<Device> deviceList = deviceMap.get(key);
            Region region = remoteRegionApi.getRegion(GetRegionDTO.builder().regionId(key).build()).getData();
            if (region == null) {
                return;
            }

            TransVipUserInfo vipUserInfo = remoteVipUserInfoApi.getByRegion(
                    VipUserQueryByRegionDTO
                            .builder()
                            .regionId(key)
                            .userId(userId)
                            .build()
            ).getData();
            boolean isVip = false;
            if (null != vipUserInfo) {
                isVip = true;
                vo.setVipEndTime(vipUserInfo.getEndTime());
            }

            String regionName = region.getName();
            vo.setRegionName(regionName);
            vo.setDeviceVO(convertVO(deviceList, deviceNickName, typeName));
            vo.setVipStatus(isVip);
            vo.setRegionId(key);

            //TODO 查询优惠券数量
            vo.setCouponsSize(0);

            //TODO 查询网盘余额
            vo.setDiskSize(BigDecimal.ZERO);
            vo.setUsedSize(BigDecimal.ZERO);
            result.add(vo);
        });
        return result;
    }

    private List<DeviceListVO> convertVO(List<Device> devices, Map<String, String> deviceName, Map<Integer, DeviceType> typeName) {
        return devices.stream().map(device -> {
            DeviceType deviceType = typeName.get(device.getDeviceTypeId());
            DeviceListVO deviceListVO = new DeviceListVO();
            deviceListVO.setDeviceName(deviceName.get(device.getTag()));
            deviceListVO.setDeviceTag(device.getTag());
            if (deviceType != null) {
                deviceListVO.setImgUrl(deviceType.getImgUrl());
                deviceListVO.setTypeName(deviceType.getName());
            }
            return deviceListVO;
        }).collect(Collectors.toList());
    }


    private void pushMQ(CloudManagerUser user, CloudManagerDeviceMatchDTO dto, Integer status, WebSocketServerEnum serverEnum) {
        WebSocketBinding binding = remoteWSBindingApi.query(WSBindingQueryDTO.builder().serverCode(serverEnum.name()).build()).getData();

        if (null == binding) {
            log.info("绑定MQ推送失败，没有服务对应绑定的ACTION, serverCode:{}", serverEnum.name());
            return;
        }

        MQBindingDTO bindingDTO = MQBindingDTO.builder()
                .phone(dto.getUserAccount())
                .userName(user.getUsername() == null ? "" : user.getUsername())
                .status(status)
                .imgUrl(user.getHeadImgUrl() == null ? "" : user.getHeadImgUrl())
                .build();
        BaseModel data = BaseModel.builder().action(binding.getAction()).code(HttpStatus.OK.value()).data(bindingDTO).build();

        JSONObject jsonObject = new JSONObject();
        jsonObject.put("data", data);
        jsonObject.put("deviceTag", dto.getDeviceTag());
        jsonObject.put("action", binding.getAction());
        //推送信息通知app
        rabbitTemplate.convertAndSend(QueueConstants.PUSH_QUEUE, jsonObject.toJSONString());
    }


    private String check(String ble, String ic) {
//        if (org.apache.commons.lang3.StringUtils.isBlank(ble)) {
//            return "ble不能为空";
//        }
        if (org.apache.commons.lang3.StringUtils.isBlank(ic)) {
            return "ic不能为空";
        }
        QaDevice device = qaDeviceService.getOne(Wrappers.<QaDevice>lambdaQuery().eq(QaDevice::getIc, ic));
        if (null == device) {
            return "绑定失败，设备未激活";
        }
//        if (device.getStatus() != 1) {
//            return "绑定失败，设备未激活";
//        }
//        if (!ic.equals(device.getIc())) {
//            return "绑定失败，非法设备";
//        }
        return null;
    }
}
