package cn.acheng1314.admin.controller;

import acheng1314.cn.model.ResponseWrap;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class MainController {

    @GetMapping("/login")
    public ResponseWrap<HttpStatus> login() {
        return ResponseWrap.<HttpStatus>instance().initHttpCode(HttpStatus.UNAUTHORIZED, "用户未登录！");
    }


}
