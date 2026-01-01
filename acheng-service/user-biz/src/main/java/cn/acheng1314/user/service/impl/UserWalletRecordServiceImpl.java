package cn.acheng1314.user.service.impl;

import cn.acheng1314.user.dto.UserWalletRecordSaveDTO;
import cn.acheng1314.user.entity.UserWalletRecord;
import cn.acheng1314.user.mapper.UserWalletRecordMapper;
import cn.acheng1314.user.service.IUserWalletRecordService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

import java.util.Objects;

@Service("userWalletRecordService")
public class UserWalletRecordServiceImpl extends ServiceImpl<UserWalletRecordMapper, UserWalletRecord> implements IUserWalletRecordService {

    @Override
    public void saveRecord(UserWalletRecordSaveDTO dto) {
        UserWalletRecord userWalletRecord = new UserWalletRecord();
        userWalletRecord.setOrderId(dto.getOrderId());
        userWalletRecord.setRegionId(dto.getRegionId());
        userWalletRecord.setDeviceTag(dto.getDeviceTag());
        userWalletRecord.setId(dto.getId());
        userWalletRecord.setBalance(dto.getBalance());
        userWalletRecord.setBusinessType(dto.getBusinessType());
        userWalletRecord.setOperation(dto.getOperation());
        userWalletRecord.setUserId(dto.getUserId());
        userWalletRecord.setPayCoin(dto.getPayCoin());
        userWalletRecord.setStatus(dto.getStatus());
        userWalletRecord.setOrderNo(dto.getOrderNo());
        this.saveOrUpdate(userWalletRecord);
    }
}
