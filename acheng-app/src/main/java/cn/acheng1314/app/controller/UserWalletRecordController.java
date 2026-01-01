package cn.acheng1314.app.controller;

import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.app.security.core.pojo.UserPrincipal;
import cn.acheng1314.user.dto.UserWalletRecordDTO;
import cn.acheng1314.user.dto.UserWalletRecordSaveDTO;
import cn.acheng1314.user.entity.UserWalletRecord;
import cn.acheng1314.user.feign.RemoteUserWalletRecordApi;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RequestMapping("user/wallet/record")
@RestController
public class UserWalletRecordController {

    @Autowired
    private RemoteUserWalletRecordApi remoteUserWalletRecordApi;

    @PostMapping("/getList")
    public ResponseWrap<PageVo<UserWalletRecord>> getList(@RequestBody UserWalletRecordDTO dto, @AuthenticationPrincipal UserPrincipal userPrincipal){
        dto.setUserId(userPrincipal.getUserId());
        return remoteUserWalletRecordApi.getList(dto);
    }
}
