package cn.acheng1314.device.controller;

import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.device.entity.AppPhoneLog;
import cn.acheng1314.device.service.IAppPhoneLogService;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/app/phone/log")
public class AppPhoneLogController {

    @Autowired
    private IAppPhoneLogService appPhoneLogService;

    @GetMapping("/getAppVersion/{terminalType}")
    public ResponseWrap<AppPhoneLog> getAppVersion(@PathVariable("terminalType") String terminalType){
        AppPhoneLog log = appPhoneLogService.getOne(Wrappers.<AppPhoneLog>lambdaQuery()
                .last("limit 0,1")
                .eq(AppPhoneLog::getTerminalType, terminalType)
                .orderByDesc(AppPhoneLog::getVersionCode));
        return ResponseWrap.<AppPhoneLog>instance().ok(log);
    }
}
