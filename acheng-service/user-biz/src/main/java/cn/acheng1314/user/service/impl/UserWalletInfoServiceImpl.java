package cn.acheng1314.user.service.impl;

import acheng1314.cn.util.SnowFlake;
import cn.acheng1314.data.utils.DistributedRedisLock;
import cn.acheng1314.user.constant.UserConstants;
import cn.acheng1314.user.dto.UserWalletCoinDTO;
import cn.acheng1314.user.dto.UserWalletOpenDTO;
import cn.acheng1314.user.dto.UserWalletRecordSaveDTO;
import cn.acheng1314.user.entity.CloudManagerUser;
import cn.acheng1314.user.entity.UserWalletInfo;
import cn.acheng1314.user.entity.UserWalletRecord;
import cn.acheng1314.user.mapper.UserWalletInfoMapper;
import cn.acheng1314.user.service.ICloudManagerUserService;
import cn.acheng1314.user.service.IUserWalletInfoService;
import cn.acheng1314.user.service.IUserWalletRecordService;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.validation.ValidationException;
import java.math.BigDecimal;

@Service("userWalletInfoService")
public class UserWalletInfoServiceImpl extends ServiceImpl<UserWalletInfoMapper, UserWalletInfo> implements IUserWalletInfoService {

    @Autowired
    private ICloudManagerUserService cloudManagerUserService;

    @Autowired
    private IUserWalletRecordService userWalletRecordService;

    @Autowired
    private DistributedRedisLock lock;

    @Override
    public void modifyCoin(UserWalletCoinDTO dto) {
        switch (dto.getType()) {
            case TOP_UP:
                topUp(dto.getAmt(), dto.getUserId(), dto.getSysCode(), dto.getOrderNo(), dto.getStatus());
                break;
            case CONSUME:
                consume(dto.getAmt(), dto.getUserId(), dto.getSysCode(), dto.getOrderNo());
                break;
        }

    }

    @Override
    public void openWallet(UserWalletOpenDTO dto) {

        CloudManagerUser user = cloudManagerUserService.getById(dto.getUserId());
        if (null == user) {
            throw new ValidationException("用户信息不存在");
        }

        if (lock.acquire(UserConstants.REGISTER_WALLET_LOCK_CACHE.concat(dto.getUserId()))){
            UserWalletInfo one = getOne(Wrappers.<UserWalletInfo>lambdaQuery().eq(UserWalletInfo::getUserId, dto.getUserId()));
            if (null != one) return;
            UserWalletInfo userWalletInfo = new UserWalletInfo();
            userWalletInfo.setUserId(dto.getUserId());
            this.save(userWalletInfo);
            lock.release(UserConstants.REGISTER_WALLET_LOCK_CACHE.concat(dto.getUserId()));
        }

    }

    /**
     * 充值
     *
     * @param topUpCoin
     * @param userId
     */
    private void topUp(BigDecimal topUpCoin, String userId, String systemCode, String orderNo, String status) {
        int index = 0;
        BigDecimal balance = null;
        while (index == 0) {
            UserWalletInfo walletInfo = this.getOne(Wrappers.<UserWalletInfo>lambdaQuery().eq(UserWalletInfo::getUserId, userId));
            if (null == walletInfo) {
                throw new ValidationException("用户钱包不存在");
            }
            balance = walletInfo.getBalance().add(topUpCoin);
            boolean update = this.update(Wrappers.<UserWalletInfo>lambdaUpdate()
                    .set(UserWalletInfo::getBalance, balance)
                    .set(UserWalletInfo::getTarget, walletInfo.getTarget() + 1)
                    .eq(UserWalletInfo::getUserId, userId)
                    .eq(UserWalletInfo::getTarget, walletInfo.getTarget()));
            if (update) {
                index = 1;
            }
        }
        //保存消费记录

        UserWalletRecord walletRecord = userWalletRecordService.getOne(Wrappers.<UserWalletRecord>lambdaQuery().eq(UserWalletRecord::getOrderNo, orderNo));
        UserWalletRecordSaveDTO recordSaveDTO = UserWalletRecordSaveDTO
                .builder()
                .id(SnowFlake.nextId() + "")
                .balance(balance)
                .businessType(systemCode)
                .userId(userId)
                .operation("+")
                .orderNo(orderNo)
                .payCoin(topUpCoin)
                .status(status)
                .build();
        if (null != walletRecord) {
            recordSaveDTO.setId(walletRecord.getId());
        }

        userWalletRecordService.saveRecord(recordSaveDTO);
    }

    /**
     * 消费
     */
    @Transactional
    public void consume(BigDecimal consumeCoin, String userId, String systemCode, String orderNo) {

        UserWalletInfo walletInfo;
        BigDecimal balance = null;
        int index = 0;
        while (index == 0) {
            walletInfo = this.getOne(Wrappers.<UserWalletInfo>lambdaQuery().eq(UserWalletInfo::getUserId, userId));
            if (null == walletInfo) {
                throw new ValidationException("用户钱包不存在");
            }
            balance = walletInfo.getBalance().subtract(consumeCoin);
            boolean update = this.update(Wrappers.<UserWalletInfo>lambdaUpdate()
                    .set(UserWalletInfo::getBalance, balance)
                    .eq(UserWalletInfo::getUserId, userId)
                    .eq(UserWalletInfo::getTarget, walletInfo.getTarget()));
            if (update) {
                index = 1;
            }
        }

        //保存消费记录
        UserWalletRecordSaveDTO recordSaveDTO = UserWalletRecordSaveDTO
                .builder()
                .balance(balance)
                .businessType(systemCode)
                .userId(userId)
                .operation("-")
                .orderNo(orderNo)
                .payCoin(consumeCoin)
                .build();
        userWalletRecordService.saveRecord(recordSaveDTO);
    }

}
