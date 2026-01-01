package cn.acheng1314.user.service;

import cn.acheng1314.user.dto.UserWalletRecordSaveDTO;
import cn.acheng1314.user.entity.UserWalletRecord;
import com.baomidou.mybatisplus.extension.service.IService;
import org.springframework.stereotype.Repository;

public interface IUserWalletRecordService extends IService<UserWalletRecord> {

    void saveRecord(UserWalletRecordSaveDTO dto);
}
