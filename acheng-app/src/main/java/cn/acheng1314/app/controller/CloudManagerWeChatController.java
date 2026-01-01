package cn.acheng1314.app.controller;

import acheng1314.cn.model.ResponseWrap;
import acheng1314.cn.util.StringUtils;
import cn.acheng1314.app.cache.WeChatTokenCache;
import cn.acheng1314.app.security.core.pojo.UserPrincipal;
import cn.acheng1314.user.dto.WeChatTokenDTO;
import cn.acheng1314.user.feign.RemoteCloudManagerUserApi;
import cn.acheng1314.user.vo.CloudManagerWeChatVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Objects;

@RestController
@RequestMapping("cloud/manager/wechat")
public class CloudManagerWeChatController {

    @Autowired
    private RemoteCloudManagerUserApi remoteCloudManagerUserApi;

    @Autowired
    private WeChatTokenCache weChatTokenCache;

    @PostMapping("/getAccessToken")
    public ResponseWrap<String> getAccessToken(@AuthenticationPrincipal UserPrincipal userPrincipal) {
        ResponseWrap<CloudManagerWeChatVO> weChatResponse = remoteCloudManagerUserApi.getWeChat(userPrincipal.getUserId());
        if (!Objects.equals(weChatResponse.getCode(), HttpStatus.OK.value())) {
            return ResponseWrap.<String>instance().initHttpCode(HttpStatus.BAD_REQUEST, weChatResponse.getMsg());
        }
        CloudManagerWeChatVO data = weChatResponse.getData();
        if (StringUtils.isEmpty(data.getRefreshToken())) {
            return ResponseWrap.<String>instance().initHttpCode(HttpStatus.PROXY_AUTHENTICATION_REQUIRED, "微信登陆失效");
        }
        return ResponseWrap.<String>instance().ok(weChatTokenCache.getAccessToken(userPrincipal.getUserId()));
    }

    @PostMapping("/updateRefreshToken")
    public ResponseWrap<Void> updateRefreshToken(@AuthenticationPrincipal UserPrincipal userPrincipal, @RequestBody WeChatTokenDTO dto){
        dto.setUserId(userPrincipal.getUserId());
        ResponseWrap<Void> responseWrap = remoteCloudManagerUserApi.updateWeChatToken(dto);

        if (!Objects.equals(responseWrap.getCode(), HttpStatus.OK.value())){
            return ResponseWrap.<Void>instance().initHttpCode(HttpStatus.BAD_REQUEST, responseWrap.getMsg());
        }
        weChatTokenCache.setAccessToken(userPrincipal.getUserId(), dto.getAccessToken(), dto.getExpiresIn());

        return responseWrap;
    }
}
