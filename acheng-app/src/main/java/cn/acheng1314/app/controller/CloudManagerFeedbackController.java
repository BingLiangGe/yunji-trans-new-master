package cn.acheng1314.app.controller;

import acheng1314.cn.model.ResponseWrap;
import acheng1314.cn.util.RequestUtils;
import cn.acheng1314.user.dto.LoginFailedRecordAddDTO;
import cn.acheng1314.user.feign.RemoteCloudManagerFeedbackApi;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("login/failed/record")
public class CloudManagerFeedbackController {

    @Autowired
    private RemoteCloudManagerFeedbackApi remoteCloudManagerFeedbackApi;

    @PostMapping("add")
    public ResponseWrap<Void> add(@RequestBody LoginFailedRecordAddDTO dto, HttpServletRequest request){
        dto.setIp(RequestUtils.getIpAddress(request));
        return remoteCloudManagerFeedbackApi.add(dto);
    }
}
