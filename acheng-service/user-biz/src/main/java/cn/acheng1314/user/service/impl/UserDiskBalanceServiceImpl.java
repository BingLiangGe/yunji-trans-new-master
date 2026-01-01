package cn.acheng1314.user.service.impl;

import acheng1314.cn.exceptions.BusinessException;
import acheng1314.cn.exceptions.ValidFailedException;
import acheng1314.cn.model.ResponseWrap;
import acheng1314.cn.util.SnowFlake;
import cn.acheng1314.data.utils.DistributedRedisLock;
import cn.acheng1314.device.dto.CloudManagerMatchUserDTO;
import cn.acheng1314.device.dto.GetDeviceByTagDTO;
import cn.acheng1314.device.entity.Device;
import cn.acheng1314.device.feign.RemoteCloudManagerDeviceApi;
import cn.acheng1314.device.feign.RemoteDeviceApi;
import cn.acheng1314.user.constant.UserConstants;
import cn.acheng1314.user.dto.*;
import cn.acheng1314.user.entity.UserDiskBalance;
import cn.acheng1314.user.entity.UserDiskDefaultConfig;
import cn.acheng1314.user.entity.UserDiskDetail;
import cn.acheng1314.user.enums.UserDiskOperationTypeEnum;
import cn.acheng1314.user.mapper.UserDiskBalanceMapper;
import cn.acheng1314.user.service.IUserDiskBalanceService;
import cn.acheng1314.user.service.IUserDiskDefaultConfigService;
import cn.acheng1314.user.service.IUserDiskDetailService;
import cn.acheng1314.user.vo.UserDiskBalanceVO;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Slf4j
@Service("userDiskBalanceService")
public class UserDiskBalanceServiceImpl extends ServiceImpl<UserDiskBalanceMapper, UserDiskBalance> implements IUserDiskBalanceService {

    @Autowired
    private RemoteDeviceApi remoteDeviceApi;

    @Autowired
    private RemoteCloudManagerDeviceApi remoteCloudManagerDeviceApi;

    @Autowired
    private DistributedRedisLock distributedRedisLock;

    @Autowired
    private IUserDiskDetailService userDiskDetailService;

    @Autowired
    private IUserDiskDefaultConfigService userDiskDefaultConfigService;

    @Override
    public ResponseWrap<UserDiskBalanceVO> getUserDiskBalanceByDeviceTag(UserDiskBalanceQueryDTO dto) {
        Device device = remoteDeviceApi.getDeviceByTag(GetDeviceByTagDTO.builder().deviceTag(dto.getDeviceTag()).build()).getData();
        if (null == device) {
            throw new ValidFailedException("设备信息不存在");
        }

        CloudManagerMatchUserDTO userDTO = remoteCloudManagerDeviceApi.getByDevice(dto.getDeviceTag()).getData();
        if (null == userDTO) {
            throw new ValidFailedException("设备未绑定");
        }

        UserDiskBalance diskBalance = this.getOne(Wrappers.<UserDiskBalance>lambdaQuery()
                .eq(UserDiskBalance::getRegionId, device.getRegionId())
                .eq(UserDiskBalance::getUserId, userDTO.getUserId()));

        UserDiskBalanceVO userDiskBalanceVO = new UserDiskBalanceVO();
        if (null == diskBalance) {
            userDiskBalanceVO.setPercentage("0");
            userDiskBalanceVO.setUsedSize("0");
            userDiskBalanceVO.setPercentage("0");
            return ResponseWrap.<UserDiskBalanceVO>instance().ok(userDiskBalanceVO);
        }
        userDiskBalanceVO.setUsedSize(diskBalance.getUsedSize().toString());
        userDiskBalanceVO.setTotalSize(diskBalance.getTotalSize().toString());
        userDiskBalanceVO.setPercentage(diskBalance.getUsedSize().divide(diskBalance.getTotalSize(), 0, RoundingMode.HALF_UP).toString());
        return ResponseWrap.<UserDiskBalanceVO>instance().ok(userDiskBalanceVO);
    }

    @Transactional
    @Override
    public ResponseWrap<Void> consume(UserDiskConsumeDTO dto) {

        boolean lock = distributedRedisLock.acquire(String.format(UserConstants.CONSUME_DISK_LOCK_CACHE, dto.getUserId(), dto.getRegionId()));

        if (!lock) {
            throw new BusinessException("业务繁忙，请稍后重试");
        }

        UserDiskBalance balance = this.getOne(Wrappers.<UserDiskBalance>lambdaQuery()
                .eq(UserDiskBalance::getRegionId, dto.getRegionId())
                .eq(UserDiskBalance::getUserId, dto.getUserId()));

        if (balance.getAvailableSize().compareTo(dto.getConsumeSize()) < 1) {
            throw new BusinessException("余额不足");
        }

        this.update(Wrappers.<UserDiskBalance>lambdaUpdate()
                .set(UserDiskBalance::getUsedSize, balance.getUsedSize().add(dto.getConsumeSize()))
                .set(UserDiskBalance::getAvailableSize, balance.getAvailableSize().subtract(dto.getConsumeSize()))
                .eq(UserDiskBalance::getRegionId, dto.getRegionId())
                .eq(UserDiskBalance::getUserId, dto.getUserId()));

        saveLog(dto.getUserId(), dto.getRegionId(), dto.getFileId(), dto.getBusinessType(), UserDiskOperationTypeEnum.getType(dto.getType()), dto.getConsumeSize());

        distributedRedisLock.release(String.format(UserConstants.CONSUME_DISK_LOCK_CACHE, dto.getUserId(), dto.getRegionId()));

        return ResponseWrap.<Void>instance().ok();
    }

    @Transactional
    @Override
    public ResponseWrap<Void> createDisk(UserDiskCreateDTO dto) {
        boolean acquire = distributedRedisLock.acquire(String.format(UserConstants.REGISTER_DISK_LOCK_CACHE, dto.getUserId(), dto.getRegionId()));
        if (!acquire) {
            throw new BusinessException("业务繁忙，请稍后重试");
        }
        UserDiskBalance userDiskBalance = getOne(Wrappers.<UserDiskBalance>lambdaQuery()
                .eq(UserDiskBalance::getRegionId, dto.getRegionId())
                .eq(UserDiskBalance::getUserId, dto.getUserId()));
        if (null != userDiskBalance) {
            return ResponseWrap.<Void>instance().ok();
        }

        UserDiskDefaultConfig defaultConfig = userDiskDefaultConfigService.getOne(Wrappers.<UserDiskDefaultConfig>lambdaQuery().eq(UserDiskDefaultConfig::getRegionId, dto.getRegionId()));

        if (null == defaultConfig) {
            throw new BusinessException("网盘余额配置为空");
        }

        userDiskBalance = new UserDiskBalance();
        userDiskBalance.setUsedSize(BigDecimal.ZERO);
        userDiskBalance.setAvailableSize(defaultConfig.getDefaultSize());
        userDiskBalance.setTotalSize(defaultConfig.getDefaultSize());
        userDiskBalance.setUserId(dto.getUserId());
        userDiskBalance.setRegionId(dto.getRegionId());
        this.save(userDiskBalance);
        distributedRedisLock.release(String.format(UserConstants.REGISTER_DISK_LOCK_CACHE, dto.getUserId(), dto.getRegionId()));
        return ResponseWrap.<Void>instance().ok();
    }


    @Transactional
    @Override
    public ResponseWrap<Void> backBalance(UserDiskConsumeDTO dto) {
        UserDiskBalance diskBalance = lock(dto.getUserId(), dto.getRegionId());

        update(Wrappers.<UserDiskBalance>lambdaUpdate()
                .set(UserDiskBalance::getUsedSize, diskBalance.getUsedSize().subtract(dto.getConsumeSize()))
                .set(UserDiskBalance::getAvailableSize, diskBalance.getAvailableSize().add(dto.getConsumeSize()))
                .eq(UserDiskBalance::getId, diskBalance.getId()));

        distributedRedisLock.release(String.format(UserConstants.CONSUME_DISK_LOCK_CACHE, dto.getUserId(), dto.getRegionId()));

        saveLog(dto.getUserId(), dto.getRegionId(), dto.getFileId(), dto.getBusinessType(), UserDiskOperationTypeEnum.getType(dto.getType()), dto.getConsumeSize());

        return ResponseWrap.<Void>instance().ok();
    }

    @Transactional
    @Override
    public ResponseWrap<Void> expandSize(UserDiskExpandDTO dto) {
        UserDiskBalance diskBalance = lock(dto.getUserId(), dto.getRegionId());

        update(Wrappers.<UserDiskBalance>lambdaUpdate()
                .set(UserDiskBalance::getTotalSize, diskBalance.getTotalSize().add(dto.getExpandSize()))
                .set(UserDiskBalance::getAvailableSize, diskBalance.getAvailableSize().add(dto.getExpandSize()))
                .eq(UserDiskBalance::getId, diskBalance.getId()));

        saveLog(dto.getUserId(), dto.getRegionId(), dto.getFileId(), dto.getBusinessType(), dto.getOperationTypeEnum(), dto.getExpandSize());

        distributedRedisLock.release(String.format(UserConstants.CONSUME_DISK_LOCK_CACHE, dto.getUserId(), dto.getRegionId()));
        return ResponseWrap.<Void>instance().ok();
    }

    @Transactional
    @Override
    public ResponseWrap<Void> reduceSize(UserDiskReduceDTO dto) {
        UserDiskBalance diskBalance = lock(dto.getUserId(), dto.getRegionId());

        update(Wrappers.<UserDiskBalance>lambdaUpdate()
                .set(UserDiskBalance::getTotalSize, diskBalance.getTotalSize().subtract(dto.getReduceSize()))
                .set(UserDiskBalance::getAvailableSize, diskBalance.getAvailableSize().subtract(dto.getReduceSize()))
                .eq(UserDiskBalance::getId, diskBalance.getId()));

        distributedRedisLock.release(String.format(UserConstants.CONSUME_DISK_LOCK_CACHE, dto.getUserId(), dto.getRegionId()));

        saveLog(dto.getUserId(), dto.getRegionId(), dto.getFileId(), dto.getBusinessType(), dto.getOperationTypeEnum(), dto.getReduceSize());

        return ResponseWrap.<Void>instance().ok();
    }

    private UserDiskBalance lock(String userId, Integer regionId) {
        boolean lock = distributedRedisLock.acquire(String.format(UserConstants.CONSUME_DISK_LOCK_CACHE, userId, regionId));

        if (!lock) {
            throw new BusinessException("业务繁忙，请稍后重试");
        }

        UserDiskBalance diskBalance = getOne(Wrappers.<UserDiskBalance>lambdaQuery()
                .eq(UserDiskBalance::getUserId, userId)
                .eq(UserDiskBalance::getRegionId, regionId));

        if (null == diskBalance) {
            throw new BusinessException("网盘信息不存在，请联系客服");
        }

        return diskBalance;
    }

    private void saveLog(String userId, Integer regionId, String fileId, String businessType, UserDiskOperationTypeEnum operationType, BigDecimal size) {
        UserDiskDetail userDiskDetail = new UserDiskDetail();
        userDiskDetail.setId(SnowFlake.nextStrId());
        userDiskDetail.setBusinessType(businessType);
        userDiskDetail.setFileId(fileId);
        userDiskDetail.setUserId(userId);
        userDiskDetail.setRegionId(regionId);
        userDiskDetail.setUseSize(size);
        if (null != operationType) userDiskDetail.setOperationType(operationType.getCode());
        userDiskDetailService.save(userDiskDetail);
    }

}
