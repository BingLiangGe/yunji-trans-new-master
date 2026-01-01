package cn.acheng1314.device.service.impl;

import acheng1314.cn.exceptions.ForbiddenException;
import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.data.utils.DistributedRedisLock;
import cn.acheng1314.device.constant.BalanceOperationEnum;
import cn.acheng1314.device.dto.voice.GetVoiceBalanceDTO;
import cn.acheng1314.device.dto.voice.ReduceVoiceBalanceDTO;
import cn.acheng1314.device.dto.voice.VoiceBalancePageDTO;
import cn.acheng1314.device.entity.DeviceSkydriveBalance;
import cn.acheng1314.device.entity.DeviceVoiceBalance;
import cn.acheng1314.device.entity.DeviceVoiceUseLog;
import cn.acheng1314.device.mapper.DeviceVoiceBalanceMapper;
import cn.acheng1314.device.service.IDeviceVoiceBalanceService;
import cn.acheng1314.device.service.IDeviceVoiceUseLogService;
import cn.acheng1314.device.utils.UuidUtils;
import cn.acheng1314.device.vo.DeviceVoiceBalancePageVo;
import cn.acheng1314.region.dto.RegionListDTO;
import cn.acheng1314.region.entity.Region;
import cn.acheng1314.region.feign.RemoteRegionApi;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.SneakyThrows;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Transactional(rollbackFor = Exception.class)
@Service
public class DeviceVoiceBalanceServiceImpl extends ServiceImpl<DeviceVoiceBalanceMapper, DeviceVoiceBalance> implements IDeviceVoiceBalanceService {

    @Autowired
    private IDeviceVoiceUseLogService deviceVoiceUseLogService;

    @Autowired
    private RemoteRegionApi remoteRegionApi;

    @Autowired
    private DistributedRedisLock lock;

    /**
     * 增加语音时长
     *
     * @param deviceTag  设备唯一标识
     * @param time       时长（秒）
     * @param regionId   区域id
     * @param timeLength 过期时长（月）
     * @param isGive     是否赠送
     */
    @SneakyThrows
    @Override
    public ResponseWrap<DeviceVoiceBalance> addBalance(String deviceTag, BigDecimal time, Integer regionId, Integer timeLength, Boolean isGive) {
        DeviceVoiceBalance voiceBalance = new DeviceVoiceBalance();
        voiceBalance.setDeviceTag(deviceTag);
        voiceBalance.setAvailableTime(time);
        voiceBalance.setTotalTime(time);
        voiceBalance.setUsedTime(BigDecimal.ZERO);
        voiceBalance.setRegionId(regionId);
        LocalDateTime expireEndTime = LocalDateTime.now().toLocalDate().atStartOfDay().plusMonths(Long.valueOf(timeLength));
        voiceBalance.setExpireTime(expireEndTime);
        voiceBalance.setIsExpire(Boolean.FALSE);
        this.save(voiceBalance);
        //新增语音使用日志表
        DeviceVoiceUseLog log = new DeviceVoiceUseLog();
        log.setId(UuidUtils.getUUID());
        log.setBalanceId(voiceBalance.getId());
        log.setDeviceTag(deviceTag);
        log.setVoiceTime(time);
        log.setOperation(BalanceOperationEnum.ADD.getCode());
        deviceVoiceUseLogService.save(log);
        return ResponseWrap.<DeviceVoiceBalance>instance().wrap(voiceBalance, "增加语音余量成功！");
    }

    /**
     * 减少语音时长
     */
    @SneakyThrows
    @Override
    public ResponseWrap<DeviceVoiceBalance> reduceBalance(ReduceVoiceBalanceDTO dto) {
        List<DeviceVoiceBalance> balanceList = this.list(Wrappers.<DeviceVoiceBalance>lambdaQuery()
                .eq(DeviceVoiceBalance::getDeviceTag, dto.getDeviceTag())
                .eq(DeviceVoiceBalance::getRegionId, dto.getRegionId())
                .eq(DeviceVoiceBalance::getIsExpire, Boolean.FALSE)
                .orderByAsc(DeviceVoiceBalance::getCreateTime)
        );
        if (CollectionUtils.isEmpty(balanceList)) {
            return ResponseWrap.<DeviceVoiceBalance>instance().initHttpCode(HttpStatus.BAD_REQUEST, "语音包余额不存在！");
        }
        DeviceVoiceBalance balance = new DeviceVoiceBalance();
        for (int i = 0; i < balanceList.size(); i++) {
            DeviceVoiceBalance voiceBalance = balanceList.get(i);
            BigDecimal availableTime = voiceBalance.getAvailableTime();
            if (availableTime.compareTo(dto.getVoiceTime()) >= 0) {
                this.saveBalance(voiceBalance, dto, dto.getVoiceTime());
                break;
            } else {
                int lastSize = balanceList.size() - 1;
                if (i == lastSize) {
                    this.saveBalance(voiceBalance, dto, dto.getVoiceTime());
                    break;
                } else {
                    if (availableTime.compareTo(dto.getVoiceTime()) >= 0) {
                        this.saveBalance(voiceBalance, dto, dto.getVoiceTime());
                        break;
                    } else {
                        dto.setVoiceTime(dto.getVoiceTime().subtract(availableTime));
                        this.saveBalance(voiceBalance, dto, availableTime);
                    }
                }
            }
            balance = voiceBalance;
        }
        return ResponseWrap.<DeviceVoiceBalance>instance().ok(balance, "减少语音时长成功！");
    }

    /**
     * 保存余额信息
     *
     * @param voiceBalance
     * @param dto
     * @param voiceTime
     */
    @SneakyThrows
    private void saveBalance(DeviceVoiceBalance voiceBalance, ReduceVoiceBalanceDTO dto, BigDecimal voiceTime) {
        String key = String.valueOf(voiceBalance.getId());
        try {
            //加锁
            boolean acquire = lock.acquire(String.valueOf(voiceBalance.getId()));
            if (!acquire){
                return;
            }
            //可用时长
            BigDecimal availableTime = voiceBalance.getAvailableTime();
            voiceBalance.setAvailableTime(availableTime.subtract(voiceTime));
            voiceBalance.setUsedTime(voiceBalance.getUsedTime().add(voiceTime));
            this.updateById(voiceBalance);
            DeviceVoiceUseLog log = new DeviceVoiceUseLog();
            BeanUtils.copyProperties(dto, log);
            log.setId(UuidUtils.getUUID());
            log.setBalanceId(voiceBalance.getId());
            log.setVoiceTime(voiceTime);
            log.setOperation(BalanceOperationEnum.REDUCE.getCode());
            deviceVoiceUseLogService.save(log);
            lock.release(String.valueOf(voiceBalance.getId()));
        } catch (Exception e) {
            log.error("减少语音时长异常：{}", e);
            lock.release(key);
            throw new ForbiddenException("减少语音时长异常！");
        }
    }


    /**
     * @param deviceTag
     * @param regionId
     * @return
     */
    @Override
    public List<DeviceVoiceBalance> queryByTagAndRegionId(String deviceTag, Integer regionId) {
        return this.list(Wrappers.<DeviceVoiceBalance>lambdaQuery()
                .eq(DeviceVoiceBalance::getRegionId, regionId)
                .eq(DeviceVoiceBalance::getDeviceTag, deviceTag)
                .eq(DeviceVoiceBalance::getIsExpire, Boolean.FALSE)
        );
    }

    /**
     * 根据时间查询余量数据
     *
     * @param localDateTime
     * @return
     */
    @Override
    public List<DeviceVoiceBalance> queryBalancesByTime(LocalDateTime localDateTime) {
        return this.list(Wrappers.<DeviceVoiceBalance>lambdaQuery()
                .eq(DeviceVoiceBalance::getIsExpire, Boolean.FALSE)
                .le(DeviceVoiceBalance::getExpireTime, localDateTime)
        );
    }

    /**
     * 分页查询语音余额列表
     *
     * @param dto
     * @return
     */
    @Override
    public ResponseWrap<PageVo<DeviceVoiceBalancePageVo>> findPage(VoiceBalancePageDTO dto) {
        IPage<DeviceVoiceBalance> page = page(new Page<>(dto.getPageNum(), dto.getPageSize()),
                Wrappers.<DeviceVoiceBalance>lambdaQuery()
                        .eq(StringUtils.isNotBlank(dto.getDeviceTag()), DeviceVoiceBalance::getDeviceTag, dto.getDeviceTag())
                        .eq(null != dto.getRegionId(), DeviceVoiceBalance::getRegionId, dto.getRegionId())
                        .eq(StringUtils.isNotBlank(dto.getAccount()), DeviceVoiceBalance::getAccount, dto.getAccount())
                        .orderByDesc(DeviceVoiceBalance::getCreateTime)
        );
        List<DeviceVoiceBalance> records = page.getRecords();
        if (CollectionUtils.isEmpty(records)) {
            return ResponseWrap.<DeviceVoiceBalancePageVo>instance().coverToPage(new Page<>(dto.getPageNum(), dto.getPageSize()), "分页查询语音余额列表成功！");
        }
        Map<Integer, Region> regionMap = new HashMap<>();
        List<Integer> regionIds = records.stream().map(DeviceVoiceBalance::getRegionId).distinct().collect(Collectors.toList());
        if (!CollectionUtils.isEmpty(regionIds)) {
            //查询区域名称
            ResponseWrap<List<Region>> responseWrap = remoteRegionApi.list(new RegionListDTO(regionIds));
            if (HttpStatus.OK.value() != responseWrap.getCode()) {
                return ResponseWrap.<PageVo<DeviceVoiceBalancePageVo>>instance().initHttpCode(HttpStatus.BAD_REQUEST, "查询区域信息失败！");
            }
            List<Region> data = responseWrap.getData();
            if (!CollectionUtils.isEmpty(data)) {
                regionMap = data.stream().collect(Collectors.toMap(Region::getId, region -> region));
            }
        }
        Map<Integer, Region> finalRegionMap = regionMap;
        List<DeviceVoiceBalancePageVo> list = records.stream().map(balance -> {
            DeviceVoiceBalancePageVo vo = new DeviceVoiceBalancePageVo();
            BeanUtils.copyProperties(balance, vo);
            //单位转行，秒->分
            BigDecimal totalTime = balance.getTotalTime();
            BigDecimal availableTime = balance.getAvailableTime();
            BigDecimal usedTime = balance.getUsedTime();
            BigDecimal decimal = new BigDecimal(60);
            if (!BigDecimal.ZERO.equals(totalTime)) {
                vo.setTotalTime(totalTime.divide(decimal, 2, RoundingMode.HALF_DOWN));
            }
            if (!BigDecimal.ZERO.equals(availableTime)) {
                vo.setAvailableTime(availableTime.divide(decimal, 2, RoundingMode.HALF_UP));
            }
            if (!BigDecimal.ZERO.equals(usedTime)) {
                vo.setUsedTime(usedTime.divide(decimal, 2, RoundingMode.HALF_UP));
            }
            Region region = finalRegionMap.get(vo.getRegionId());
            if (null != region) {
                vo.setRegionName(region.getName());
            }
            return vo;
        }).collect(Collectors.toList());
        IPage<DeviceVoiceBalancePageVo> result = new Page<>(dto.getPageNum(), dto.getPageSize());
        result.setTotal(page.getTotal());
        result.setRecords(list);
        return ResponseWrap.<DeviceVoiceBalancePageVo>instance().coverToPage(result, "分页查询语音余额列表成功！");
    }

    /**
     * 根据设备识别号和渠道查询语音包余额
     *
     * @param dto
     * @return
     */
    @Override
    public ResponseWrap<DeviceVoiceBalance> queryByTagAndChannel(GetVoiceBalanceDTO dto) {
        List<DeviceVoiceBalance> balanceList = this.list(Wrappers.<DeviceVoiceBalance>lambdaQuery()
                .eq(DeviceVoiceBalance::getDeviceTag, dto.getDeviceTag())
                .eq(DeviceVoiceBalance::getRegionId, dto.getRegionId())
                .eq(DeviceVoiceBalance::getIsExpire, Boolean.FALSE)
                .orderByDesc(DeviceVoiceBalance::getCreateTime)
        );
        if (CollectionUtils.isEmpty(balanceList)) {
            return ResponseWrap.<DeviceVoiceBalance>instance().wrap(new DeviceVoiceBalance(), "查询成功");
        }
        DeviceVoiceBalance result = balanceList.get(balanceList.size() - 1);
        BigDecimal totalAvailableTime = balanceList.stream().map(DeviceVoiceBalance::getAvailableTime).reduce(BigDecimal::add).get();
        result.setAvailableTime(totalAvailableTime);
        return ResponseWrap.<DeviceVoiceBalance>instance().wrap(result, "查询成功");
    }

    /**
     * 根据设备识别号查询语音包余额
     *
     * @param deviceTag
     * @return
     */
    @Override
    public ResponseWrap<List<DeviceVoiceBalance>> queryBalancesByTag(String deviceTag) {
        List<DeviceVoiceBalance> balanceList = this.list(Wrappers.<DeviceVoiceBalance>lambdaQuery()
                .eq(DeviceVoiceBalance::getDeviceTag, deviceTag));
        return ResponseWrap.<List<DeviceVoiceBalance>>instance().wrap(balanceList, "查询成功");
    }
}
