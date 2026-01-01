package cn.acheng1314.device.service.impl;

import acheng1314.cn.exceptions.BusinessException;
import acheng1314.cn.exceptions.ForbiddenException;
import acheng1314.cn.exceptions.ParamsException;
import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.data.utils.DistributedRedisLock;
import cn.acheng1314.device.constant.BalanceOperationEnum;
import cn.acheng1314.device.constant.SkydriveTypeEnum;
import cn.acheng1314.device.dto.skydrive.GetSkyDriveBalanceDTO;
import cn.acheng1314.device.dto.skydrive.ReduceSkydriveBalanceDTO;
import cn.acheng1314.device.dto.skydrive.SkydriveBalancePageDTO;
import cn.acheng1314.device.entity.*;
import cn.acheng1314.device.mapper.DeviceSkydriveBalanceMapper;
import cn.acheng1314.device.service.*;
import cn.acheng1314.device.utils.UuidUtils;
import cn.acheng1314.device.vo.DefaultBalanceVO;
import cn.acheng1314.device.vo.DeviceSkydriveBalanceVo;
import cn.acheng1314.operator.constant.ActivityTypeEnum;
import cn.acheng1314.operator.constant.DeviceResourcesEnum;
import cn.acheng1314.operator.constant.ExpireTypeEnum;
import cn.acheng1314.operator.dto.GetActivityByRegionOrTypeDTO;
import cn.acheng1314.operator.feign.RemoteActivityApi;
import cn.acheng1314.operator.vo.ResourceDetailVO;
import cn.acheng1314.region.dto.RegionListDTO;
import cn.acheng1314.region.entity.Region;
import cn.acheng1314.region.feign.RemoteRegionApi;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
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

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Transactional(rollbackFor = Exception.class)
@Service
@Slf4j
public class DeviceSkydriveBalanceServiceImpl extends ServiceImpl<DeviceSkydriveBalanceMapper, DeviceSkydriveBalance> implements IDeviceSkydriveBalanceService {

    @Autowired
    private IDeviceSkydriveUseLogService deviceSkydriveUseLogService;

    @Autowired
    private DistributedRedisLock lock;

    @Autowired
    private RemoteRegionApi remoteRegionApi;

    @Autowired
    private RemoteActivityApi remoteActivityApi;

    @Autowired
    private IDeviceVoiceBalanceService deviceVoiceBalanceService;

    @Autowired
    private IDeviceCouponRelService deviceCouponRelService;

    @Autowired
    private IDeviceVoiceUseLogService deviceVoiceUseLogService;

    /**
     * 添加网盘容量
     *
     * @param deviceTag  设备标识
     * @param size       容量大小（kb）
     * @param regionId   区域id
     * @param type       网盘类型
     * @param timeLength 网盘时间长度(月)
     */
    @SneakyThrows
    @Override
    public ResponseWrap<DeviceSkydriveBalance> addBalance(String deviceTag, BigDecimal size, Integer regionId, String type, Integer timeLength) {
        DeviceSkydriveBalance skydriveBalance = this.getOne(Wrappers.<DeviceSkydriveBalance>lambdaQuery()
                .eq(DeviceSkydriveBalance::getDeviceTag, deviceTag)
                .eq(DeviceSkydriveBalance::getRegionId, regionId)
                .eq(DeviceSkydriveBalance::getType, type)
        );
        if (null == skydriveBalance) {
            //设置套餐id
            skydriveBalance = new DeviceSkydriveBalance();
            skydriveBalance.setDeviceTag(deviceTag);
            skydriveBalance.setAvailableSize(size);
            skydriveBalance.setTotalSize(size);
            skydriveBalance.setUsedSize(BigDecimal.ZERO);
            skydriveBalance.setRegionId(regionId);
            skydriveBalance.setType(type);
            LocalDateTime now = LocalDateTime.now();
            LocalDateTime plusMonthsTime = now.plusMonths(Long.valueOf(timeLength));
            skydriveBalance.setExpireTime(plusMonthsTime);
            skydriveBalance.setIsExpire(false);
            this.save(skydriveBalance);
            //新增语音使用日志表
            DeviceSkydriveUseLog log = new DeviceSkydriveUseLog();
            log.setId(UuidUtils.getUUID());
            log.setBalanceId(skydriveBalance.getId());
            log.setDeviceTag(deviceTag);
            log.setFileSize(size);
            log.setSkydriveType(skydriveBalance.getType());
            log.setOperation(BalanceOperationEnum.ADD.getCode());
            deviceSkydriveUseLogService.save(log);
            return ResponseWrap.<DeviceSkydriveBalance>instance().wrap(skydriveBalance, "增加网盘容量成功");
        }
        String key = String.valueOf(skydriveBalance.getId());
        try {
            //加锁
            boolean acquire = lock.acquire(key);
            if (!acquire){
                return ResponseWrap.<DeviceSkydriveBalance>instance().initHttpCode(HttpStatus.BAD_REQUEST, "系统繁忙，请稍后再试");
            }
            //可用容量
            skydriveBalance.setTotalSize(size);
            skydriveBalance.setAvailableSize(size.subtract(skydriveBalance.getUsedSize()));
            boolean isExpire = skydriveBalance.getIsExpire();
            LocalDateTime expireBeginTime;
            if (isExpire) {
                //已过期
                expireBeginTime = LocalDateTime.now();
            } else {
                //未过期
                expireBeginTime = skydriveBalance.getExpireTime();
            }
            LocalDateTime expireEndTime = expireBeginTime.plusMonths(Long.valueOf(timeLength));
            skydriveBalance.setExpireTime(expireEndTime);
            skydriveBalance.setIsExpire(Boolean.FALSE);
            this.updateById(skydriveBalance);
            DeviceSkydriveUseLog log = new DeviceSkydriveUseLog();
            log.setId(UuidUtils.getUUID());
            log.setBalanceId(skydriveBalance.getId());
            log.setOperation(BalanceOperationEnum.ADD.getCode());
            deviceSkydriveUseLogService.save(log);
            lock.release(key);
            return ResponseWrap.<DeviceSkydriveBalance>instance().wrap(skydriveBalance, "增加网盘容量成功");
        } catch (Exception e) {
            log.error("添加网盘容量异常：", e);
            lock.release(key);
            throw new ForbiddenException("添加网盘容量异常！");
        }
    }

    /**
     * 减少网盘容量
     */
    @SneakyThrows
    @Override
    public ResponseWrap<DeviceSkydriveBalance> reduceBalance(ReduceSkydriveBalanceDTO dto) {
        DeviceSkydriveBalance skydriveBalance = this.getOne(Wrappers.<DeviceSkydriveBalance>lambdaQuery()
                .eq(DeviceSkydriveBalance::getDeviceTag, dto.getDeviceTag())
                .eq(DeviceSkydriveBalance::getRegionId, dto.getRegionId())
                .eq(DeviceSkydriveBalance::getType, dto.getType())
                .eq(DeviceSkydriveBalance::getIsExpire, Boolean.FALSE)
        );
        if (null == skydriveBalance) {
            return ResponseWrap.<DeviceSkydriveBalance>instance().initHttpCode(HttpStatus.BAD_REQUEST, "网盘余额不存在");
        }
        String key = String.valueOf(skydriveBalance.getId());
        try {
            //加锁
            boolean acquire = lock.acquire(key);
            if (!acquire){
                return ResponseWrap.<DeviceSkydriveBalance>instance().initHttpCode(HttpStatus.BAD_REQUEST, "系统繁忙，请稍后再试");
            }
            //可用容量
            BigDecimal availableSize = skydriveBalance.getAvailableSize();
            //已用容量
            BigDecimal usedSize = skydriveBalance.getUsedSize();
            skydriveBalance.setAvailableSize(availableSize.subtract(dto.getFileSize()));
            skydriveBalance.setUsedSize(usedSize.add(dto.getFileSize()));
            this.updateById(skydriveBalance);
            DeviceSkydriveUseLog log = new DeviceSkydriveUseLog();
            BeanUtils.copyProperties(dto, log);
            log.setId(UuidUtils.getUUID());
            log.setBalanceId(skydriveBalance.getId());
            log.setOperation(BalanceOperationEnum.REDUCE.getCode());
            deviceSkydriveUseLogService.save(log);
            lock.release(key);
            return ResponseWrap.<DeviceSkydriveBalance>instance().wrap(skydriveBalance, "减少网盘容量成功");
        } catch (Exception e) {
            log.error("减少网盘容量异常：", e);
            lock.release(key);
            throw new ForbiddenException("减少网盘容量异常！");
        }
    }

    /**
     * 分页查询网盘余额
     *
     * @param dto
     * @return
     */
    @Override
    public ResponseWrap<PageVo<DeviceSkydriveBalanceVo>> findPage(SkydriveBalancePageDTO dto) {
        LambdaQueryWrapper<DeviceSkydriveBalance> wrapper = Wrappers.<DeviceSkydriveBalance>lambdaQuery()
                .eq(DeviceSkydriveBalance::getType, dto.getType())
                .eq(StringUtils.isNotBlank(dto.getDeviceTag()), DeviceSkydriveBalance::getDeviceTag, dto.getDeviceTag())
                .eq(null != dto.getRegionId(), DeviceSkydriveBalance::getRegionId, dto.getRegionId())
                .eq(StringUtils.isNotBlank(dto.getAccount()), DeviceSkydriveBalance::getAccount, dto.getAccount())
                .ge(null != dto.getBeginTime(), DeviceSkydriveBalance::getExpireTime, dto.getBeginTime())
                .le(null != dto.getEndTime(), DeviceSkydriveBalance::getExpireTime, dto.getEndTime())
                .orderByDesc(DeviceSkydriveBalance::getCreateTime);
        if (null != dto.getIsExpiring() && Boolean.TRUE.equals(dto.getIsExpiring())) {
            //即将过期
            LocalDateTime now = LocalDateTime.now();
            LocalDateTime localDateTime = now.plusDays(10).toLocalDate().atStartOfDay();
            wrapper.le(DeviceSkydriveBalance::getExpireTime, localDateTime);
        }
        IPage<DeviceSkydriveBalance> page = page(new Page<>(dto.getPageNum(), dto.getPageSize()), wrapper);
        List<DeviceSkydriveBalance> records = page.getRecords();
        LocalDateTime now = LocalDateTime.now().toLocalDate().atStartOfDay();
        if (CollectionUtils.isEmpty(records)) {
            return ResponseWrap.<DeviceSkydriveBalanceVo>instance().coverToPage(new Page<>(dto.getPageNum(), dto.getPageSize()), "分页查询网盘余额列表成功！");
        }
        Map<Integer, Region> regionMap = new HashMap<>();
        List<Integer> regionIds = records.stream().map(DeviceSkydriveBalance::getRegionId).distinct().collect(Collectors.toList());
        if (!CollectionUtils.isEmpty(regionIds)) {
            //查询区域名称
            ResponseWrap<List<Region>> responseWrap = remoteRegionApi.list(new RegionListDTO(regionIds));
            if (HttpStatus.OK.value() != responseWrap.getCode()) {
                return ResponseWrap.<PageVo<DeviceSkydriveBalanceVo>>instance().initHttpCode(HttpStatus.BAD_REQUEST, "查询区域信息失败！");
            }
            List<Region> data = responseWrap.getData();
            if (!CollectionUtils.isEmpty(data)) {
                regionMap = data.stream().collect(Collectors.toMap(Region::getId, region -> region));
            }
        }
        Map<Integer, Region> finalRegionMap = regionMap;
        List<DeviceSkydriveBalanceVo> collect = records.stream().map(balance -> {
            DeviceSkydriveBalanceVo balanceVo = new DeviceSkydriveBalanceVo();
            BeanUtils.copyProperties(balance, balanceVo);
            Region region = finalRegionMap.get(balance.getRegionId());
            if (null != region) {
                balanceVo.setRegionName(region.getName());
            }
//            //单位转行，kb -> GB
//            BigDecimal totalSize = balanceVo.getTotalSize();
//            BigDecimal availableSize = balanceVo.getAvailableSize();
//            BigDecimal usedSize = balanceVo.getUsedSize();
//            BigDecimal decimal = new BigDecimal(1024 * 1024);
//            if (!BigDecimal.ZERO.equals(totalSize)) {
//                balanceVo.setTotalSize(totalSize.divide(decimal, 2, RoundingMode.HALF_DOWN));
//            }
//            if (!BigDecimal.ZERO.equals(availableSize)) {
//                balanceVo.setAvailableSize(availableSize.divide(decimal, 2, RoundingMode.HALF_UP));
//            }
//            if (!BigDecimal.ZERO.equals(usedSize)) {
//                balanceVo.setUsedSize(usedSize.divide(decimal, 2, RoundingMode.HALF_UP));
//            }
            LocalDateTime expireTime = balanceVo.getExpireTime();
            Duration duration = Duration.between(now, expireTime);
            balanceVo.setSurplusDays(duration.toDays());
            return balanceVo;
        }).collect(Collectors.toList());
        IPage<DeviceSkydriveBalanceVo> result = new Page<>(dto.getPageNum(), dto.getPageSize());
        result.setTotal(page.getTotal());
        result.setRecords(collect);
        return ResponseWrap.<DeviceSkydriveBalanceVo>instance().coverToPage(result, "分页查询网盘余额列表成功");
    }

    /**
     * 根据设备识别号和渠道查询网盘余额
     *
     * @param dto
     * @return
     */
    @Override
    public ResponseWrap<DeviceSkydriveBalance> queryByTagAndChannel(GetSkyDriveBalanceDTO dto) {
        DeviceSkydriveBalance balance = this.getOne(Wrappers.<DeviceSkydriveBalance>lambdaQuery()
                .eq(DeviceSkydriveBalance::getDeviceTag, dto.getDeviceTag())
                .eq(DeviceSkydriveBalance::getRegionId, dto.getRegionId())
                .eq(DeviceSkydriveBalance::getType, dto.getType())
        );
        return ResponseWrap.<DeviceSkydriveBalance>instance().wrap(balance, "查询成功");
    }

    /**
     * 根据设备号查询所有渠道网盘余额
     *
     * @param deviceTag
     * @return
     */
    @Override
    public ResponseWrap<List<DeviceSkydriveBalance>> queryBalancesByTag(String deviceTag) {
        List<DeviceSkydriveBalance> balanceList = this.list(Wrappers.<DeviceSkydriveBalance>lambdaQuery()
                .eq(DeviceSkydriveBalance::getDeviceTag, deviceTag)
                .eq(DeviceSkydriveBalance::getIsExpire, Boolean.FALSE)
        );
        return ResponseWrap.<List<DeviceSkydriveBalance>>instance().wrap(balanceList, "查询成功");
    }

    /**
     * 激活初始化余额
     */
    @SneakyThrows
    @Override
    public void addBalanceByDeviceActive(Device device) {
        try {
            String deviceTag = device.getTag();
            //查询激活活动信息
            GetActivityByRegionOrTypeDTO dto = new GetActivityByRegionOrTypeDTO();
            dto.setDeviceIsActivate(Boolean.FALSE);
            dto.setRegionId(device.getRegionId());
            dto.setDeviceTypeId(device.getDeviceTypeId());
            dto.setDeviceTag(deviceTag);
            ResponseWrap<List<ResourceDetailVO>> responseWrap = remoteActivityApi.getActivityByRegionOrType(dto);
            if (HttpStatus.OK.value() != responseWrap.getCode()) {
                throw new ParamsException("查询资源信息失败！");
            }
            List<ResourceDetailVO> data = responseWrap.getData();
            DefaultBalanceVO defaultConfig = this.getDefaultConfig();
            if (CollectionUtils.isNotEmpty(data)) {
                Map<String, ResourceDetailVO> detailVOMap = data.stream()
                        .collect(Collectors.toMap(ResourceDetailVO::getResourceType, resourceDetailVO -> resourceDetailVO));
                ResourceDetailVO voiceResource = detailVOMap.get(DeviceResourcesEnum.VOICE.getCode());
                if (null != voiceResource) {
                    if (ActivityTypeEnum.RESOURCES.getCode().equals(voiceResource.getActivityType())) {
                        //设备资源
                        BigDecimal bigDecimal = BigDecimal.valueOf(voiceResource.getSize() * 60).setScale(0, BigDecimal.ROUND_HALF_UP);
                        ExpireTypeEnum typeEnum = ExpireTypeEnum.valueOf(voiceResource.getExpireType());
                        LocalDateTime expireTime = this.getExpireTime(typeEnum, voiceResource);
                        this.addVoiceBalance(deviceTag, device.getRegionId(), bigDecimal, expireTime);
                    } else {
                        LocalDateTime beginTime = voiceResource.getBeginTime();
                        LocalDateTime endTime = voiceResource.getEndTime();
                        String expireType = voiceResource.getExpireType();
                        String expireTimeStr = voiceResource.getExpireTimeStr();
                        log.info("添加设备语音包优惠劵信息，resourceType:{},couponId:{}", voiceResource.getResourceType(), voiceResource.getResourceId());
                        this.addCouponRel(voiceResource.getResourceType(), voiceResource.getResourceId(), deviceTag,
                                expireType, beginTime, endTime, expireTimeStr);
                    }
                } else {
                    log.info("添加默认语音包余量信息");
                    this.addVoiceBalance(deviceTag, device.getRegionId(), defaultConfig.getVoiceDefaultTime(), defaultConfig.getVoiceExpireTime());
                }
                ResourceDetailVO localSkydriveResource = detailVOMap.get(DeviceResourcesEnum.LOCAL.getCode());
                if (null != localSkydriveResource) {
                    if (ActivityTypeEnum.RESOURCES.getCode().equals(localSkydriveResource.getActivityType())) {
                        BigDecimal bigDecimal = BigDecimal.valueOf(localSkydriveResource.getSize() * 1024 * 1024).setScale(0, BigDecimal.ROUND_HALF_UP);
                        ExpireTypeEnum typeEnum = ExpireTypeEnum.valueOf(localSkydriveResource.getExpireType());
                        LocalDateTime expireTime = this.getExpireTime(typeEnum, localSkydriveResource);
                        this.addSkydriveBalance(deviceTag, device.getRegionId(), bigDecimal, SkydriveTypeEnum.LOCAL, expireTime);
                    } else {
                        //添加优惠劵
                        String expireType = localSkydriveResource.getExpireType();
                        LocalDateTime beginTime = localSkydriveResource.getBeginTime();
                        LocalDateTime endTime = localSkydriveResource.getEndTime();
                        String expireTimeStr = localSkydriveResource.getExpireTimeStr();
                        log.info("添加设备本地网盘优惠劵信息,resourceType:{},couponId:{}", localSkydriveResource.getResourceType(), localSkydriveResource.getResourceId());
                        this.addCouponRel(localSkydriveResource.getResourceType(),
                                localSkydriveResource.getResourceId(), deviceTag, expireType, beginTime, endTime, expireTimeStr
                        );
                    }
                } else {
                    log.info("添加默认网盘余量信息");
                    this.addSkydriveBalance(deviceTag, device.getRegionId(), defaultConfig.getSkyDriveDefaultSize(), SkydriveTypeEnum.LOCAL, defaultConfig.getSkydriverExpireTime());
                }
            } else {
                log.info("添加网盘和语音包默认余量信息");
                this.addSkydriveBalance(deviceTag, device.getRegionId(), defaultConfig.getSkyDriveDefaultSize(), SkydriveTypeEnum.LOCAL, defaultConfig.getSkydriverExpireTime());
                this.addVoiceBalance(deviceTag, device.getRegionId(), defaultConfig.getVoiceDefaultTime(), defaultConfig.getVoiceExpireTime());
            }
        } catch (Exception e) {
            log.error("激活初始化余额异常：", e);
            throw new ParamsException("初始化余额信息异常");
        }
    }

    /**
     * 根据时间查询余量数据
     *
     * @param localDateTime
     * @return
     */
    @Override
    public List<DeviceSkydriveBalance> queryBalancesByTime(LocalDateTime localDateTime) {
        return this.list(Wrappers.<DeviceSkydriveBalance>lambdaQuery()
                .eq(DeviceSkydriveBalance::getIsExpire, Boolean.FALSE)
                .le(DeviceSkydriveBalance::getExpireTime, localDateTime)
        );
    }

    /**
     * 获取默认数据
     *
     * @return
     */
    private DefaultBalanceVO getDefaultConfig() {
        //网盘默认赠送100MB
        BigDecimal skyDriveDefaultSize = BigDecimal.valueOf(100 * 1024).setScale(0, BigDecimal.ROUND_HALF_UP);
        //时长默认赠送30分钟
        BigDecimal voiceDefaultTime = BigDecimal.valueOf(30 * 60).setScale(0, BigDecimal.ROUND_HALF_UP);
        LocalDateTime now = LocalDateTime.now().toLocalDate().atStartOfDay();
        LocalDateTime skydriverExpireTime = now.plusYears(200);
        LocalDateTime voiceExpireTime = now.plusYears(2);
        DefaultBalanceVO vo = new DefaultBalanceVO();
        vo.setVoiceExpireTime(voiceExpireTime);
        vo.setSkydriverExpireTime(skydriverExpireTime);
        vo.setSkyDriveDefaultSize(skyDriveDefaultSize);
        vo.setVoiceDefaultTime(voiceDefaultTime);
        return vo;
    }

    /**
     * 添加语音包余量
     */
    private void addVoiceBalance(String deviceTag, Integer regionId, BigDecimal voiceTime, LocalDateTime expireTime) {
        List<DeviceVoiceBalance> list = deviceVoiceBalanceService.list(Wrappers.<DeviceVoiceBalance>lambdaQuery()
                .eq(DeviceVoiceBalance::getDeviceTag, deviceTag)
                .eq(DeviceVoiceBalance::getIsGive, Boolean.TRUE)
        );
        if (CollectionUtils.isEmpty(list)) {
            //语音包时长添加
            DeviceVoiceBalance voiceBalance = DeviceVoiceBalance.defaultBuilder(deviceTag, regionId, voiceTime, expireTime, Boolean.TRUE);
            deviceVoiceBalanceService.save(voiceBalance);
            DeviceVoiceUseLog log = new DeviceVoiceUseLog();
            log.setId(UuidUtils.getUUID());
            log.setBalanceId(voiceBalance.getId());
            log.setDeviceTag(deviceTag);
            log.setVoiceTime(voiceTime);
            log.setOperation(BalanceOperationEnum.ADD.getCode());
            deviceVoiceUseLogService.save(log);
        }
    }

    /**
     * 添加网盘余量
     */
    private void addSkydriveBalance(String deviceTag, Integer regionId, BigDecimal size, SkydriveTypeEnum type, LocalDateTime expireTime) {
        List<DeviceSkydriveBalance> skydriveBalanceList = this.list(Wrappers.<DeviceSkydriveBalance>lambdaQuery().eq(DeviceSkydriveBalance::getDeviceTag, deviceTag));
        if (CollectionUtils.isEmpty(skydriveBalanceList)) {
            //网盘余额添加
            this.saveSkydriveBalance(deviceTag, regionId, size, type, expireTime);
        } else {
            Map<String, DeviceSkydriveBalance> skydriveBalanceMap = skydriveBalanceList.stream()
                    .collect(Collectors.toMap(DeviceSkydriveBalance::getType, deviceSkydriveBalance -> deviceSkydriveBalance));
            DeviceSkydriveBalance skydriveBalance = skydriveBalanceMap.get(type.getCode());
            if (null == skydriveBalance) {
                //网盘余额添加
                this.saveSkydriveBalance(deviceTag, regionId, size, type, expireTime);
            }
        }
    }

    /**
     * 保存余额数据
     *
     * @param deviceTag
     * @param regionId
     * @param size
     * @param type
     * @param expireTime
     */
    private void saveSkydriveBalance(String deviceTag, Integer regionId, BigDecimal size, SkydriveTypeEnum type, LocalDateTime expireTime) {
        //网盘余额添加
        DeviceSkydriveBalance skydriveBalance = DeviceSkydriveBalance.defaultBuilder(deviceTag, regionId, size, type, expireTime);
        this.save(skydriveBalance);
        DeviceSkydriveUseLog log = new DeviceSkydriveUseLog();
        log.setId(UuidUtils.getUUID());
        log.setSkydriveType(type.getCode());
        log.setBalanceId(skydriveBalance.getId());
        log.setFileSize(size);
        log.setOperation(BalanceOperationEnum.ADD.getCode());
        deviceSkydriveUseLogService.save(log);
    }

    /**
     * 添加优惠劵信息
     *
     * @param resourceType  资源类型（LOCAL，INTER，VOICE）
     * @param couponId      优惠劵id
     * @param deviceTag     设备编号
     * @param expireType    过期时间类型（长期，指定时间）
     * @param beginTime     开始时间
     * @param endTime       结束时间
     * @param expireTimeStr 过期时间
     */
    private void addCouponRel(String resourceType, Long couponId, String deviceTag, String expireType,
                              LocalDateTime beginTime, LocalDateTime endTime, String expireTimeStr) {
        DeviceCouponRel deviceCouponRel = deviceCouponRelService.queryByTypeAndCouponId(resourceType, couponId, deviceTag);
        if (null == deviceCouponRel) {
            deviceCouponRel = new DeviceCouponRel();
            deviceCouponRel.setCouponId(couponId);
            deviceCouponRel.setCouponType(resourceType);
            deviceCouponRel.setDeviceTag(deviceTag);
            deviceCouponRel.setIsUsed(Boolean.FALSE);
            if (ExpireTypeEnum.EXPIRE_DATE.getCode().equals(expireType)) {
                beginTime = LocalDateTime.now().toLocalDate().atStartOfDay();
                Integer days = Integer.valueOf(expireTimeStr);
                endTime = LocalDateTime.now().plusDays(days);
            }
            deviceCouponRel.setBeginTime(beginTime);
            deviceCouponRel.setEndTime(endTime);
            deviceCouponRel.setIsExpire(Boolean.FALSE);
            deviceCouponRelService.save(deviceCouponRel);
        }
    }

    /**
     * 获取过期时间
     *
     * @return
     */
    @SneakyThrows
    private LocalDateTime getExpireTime(ExpireTypeEnum typeEnum, ResourceDetailVO detailVO) {
        LocalDateTime localDateTime;
        switch (typeEnum) {
            case LONG_TERM:
                localDateTime = LocalDateTime.now().toLocalDate().atStartOfDay().plusYears(200);
                return localDateTime;
            case SPECIFY_TIME:
                LocalDateTime beginTime = detailVO.getBeginTime();
                LocalDateTime endTime = detailVO.getEndTime();
                if (beginTime.isAfter(LocalDateTime.now())) {
                    localDateTime = null;
                } else {
                    localDateTime = endTime;
                }
                return localDateTime;
            case EXPIRE_DATE:
                Integer date = Integer.valueOf(detailVO.getExpireTimeStr());
                localDateTime = LocalDateTime.now().toLocalDate().atStartOfDay().plusDays(date);
                return localDateTime;
            default:
                throw new ParamsException("类型有误！");
        }
    }
}
