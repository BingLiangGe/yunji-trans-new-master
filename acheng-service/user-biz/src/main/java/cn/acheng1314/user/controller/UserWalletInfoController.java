package cn.acheng1314.user.controller;

import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.user.dto.UserWalletCoinDTO;
import cn.acheng1314.user.dto.UserWalletConsumeDTO;
import cn.acheng1314.user.entity.UserWalletInfo;
import cn.acheng1314.user.service.IUserWalletInfoService;
import cn.acheng1314.user.vo.UserWalletInfoVO;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@RequestMapping("user/wallet/info")
@RestController
public class UserWalletInfoController {

    @Autowired
    private IUserWalletInfoService userWalletInfoService;


    @PostMapping("modifyCoin")
    public ResponseWrap<Void> modifyCoin(@RequestBody UserWalletCoinDTO dto) {
        userWalletInfoService.modifyCoin(dto);
        return ResponseWrap.<Void>instance().ok();
    }

    /**
     * 根据用户id获取钱包余额
     * @param userId
     * @return
     */
    @GetMapping("getWalletByUserId/{userId}")
    public ResponseWrap<UserWalletInfoVO> getWalletByUserId(@PathVariable("userId") String userId) {
        UserWalletInfo walletInfo = userWalletInfoService.getOne(Wrappers.<UserWalletInfo>lambdaQuery().eq(UserWalletInfo::getUserId, userId));
        if (null == walletInfo) {
//            return ResponseWrap.<UserWalletInfoVO>instance().fail("用户不存在");
            UserWalletInfoVO vo = new UserWalletInfoVO();
            vo.setBalance(BigDecimal.ZERO);
            return ResponseWrap.<UserWalletInfoVO>instance().ok(vo);
        }
        UserWalletInfoVO vo = UserWalletInfoVO
                .builder()
                .balance(walletInfo.getBalance())
                .freezeBalance(walletInfo.getFreezeBalance())
                .status(walletInfo.getStatus())
                .userId(walletInfo.getUserId())
                .build();
        return ResponseWrap.<UserWalletInfoVO>instance().ok(vo);
    }

    /**
     * 钱包消费
     * @param dto
     * @return
     */
    @PostMapping("/consume")
    public ResponseWrap<Void> consume(@RequestBody UserWalletConsumeDTO dto){
        userWalletInfoService.consume(dto.getAmount(), dto.getUserId(), dto.getSystemCode(), dto.getOrderNo());
        return ResponseWrap.<Void>instance().ok();
    }

}
