package cn.acheng1314.app.controller;


import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.user.dto.*;
import cn.acheng1314.user.feign.RemoteUserApi;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Slf4j
public class UserController {

    @Autowired
    private RemoteUserApi remoteUserApi;

    @PostMapping("/user/register")
    public ResponseWrap register(UserRegisterDTO dto) {
        return remoteUserApi.register(dto);
    }

}
