package cn.acheng1314.app.controller;

import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.app.security.core.pojo.UserPrincipal;
import cn.acheng1314.user.feign.RemoteUserWalletInfoApi;
import cn.acheng1314.user.vo.UserWalletInfoVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


@RequestMapping("user/wallet")
@RestController
public class UserWalletController {

    @Autowired
    private RemoteUserWalletInfoApi remoteUserWalletInfoApi;

    @GetMapping("/getWallet")
    public ResponseWrap<UserWalletInfoVO> getWallet(@AuthenticationPrincipal UserPrincipal userPrincipal){
        return remoteUserWalletInfoApi.getWalletByUserId(userPrincipal.getUserId());
    }


}
