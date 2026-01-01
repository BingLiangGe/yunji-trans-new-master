package cn.acheng1314.app.controller;

import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.app.vo.AppUpdateVO;
import cn.acheng1314.device.entity.AppPhoneLog;
import cn.acheng1314.device.feign.RemoteAppPhoneLogApi;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/app/version")
public class AppVersionController {

    @Autowired
    private RemoteAppPhoneLogApi remoteAppPhoneLogApi;

    @PostMapping("/getAppVersion")
    ResponseWrap<AppPhoneLog> getAppVersion(@Validated @RequestBody AppUpdateVO appUpdateVO){
        return remoteAppPhoneLogApi.getAppVersion(appUpdateVO.getTerminalType());
    }
}
