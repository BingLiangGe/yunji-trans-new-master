package cn.acheng1314.user.service;

import cn.acheng1314.user.dto.UserWalletCoinDTO;
import cn.acheng1314.user.dto.UserWalletOpenDTO;
import cn.acheng1314.user.entity.UserWalletInfo;
import com.baomidou.mybatisplus.extension.service.IService;

import java.math.BigDecimal;

public interface IUserWalletInfoService extends IService<UserWalletInfo> {

    /**
     * 修改余额
     */
    void modifyCoin(UserWalletCoinDTO dto);

    /**
     * 开通钱包
     * @param dto
     */
    void openWallet(UserWalletOpenDTO dto);

    /**
     * 消费
     * @param consumeCoin
     * @param userId
     * @param systemCode
     * @param orderNo
     */
    void consume(BigDecimal consumeCoin, String userId, String systemCode, String orderNo);
}
