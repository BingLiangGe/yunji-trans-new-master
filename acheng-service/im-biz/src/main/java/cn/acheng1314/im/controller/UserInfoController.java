package cn.acheng1314.im.controller;

import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.im.dto.UserInfoDTO;
import cn.acheng1314.im.entity.UserInfo;
import cn.acheng1314.im.service.IUserInfoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 用户信息控制器
 */
@RestController
@RequestMapping("user")
public class UserInfoController {

    @Autowired
    private IUserInfoService userInfoService;

    /**
     * 用户注册
     *
     * @return
     */
    @PostMapping("/register")
    public ResponseWrap<Void> register(@RequestBody UserInfoDTO dto) {
        userInfoService.register(dto);
        return ResponseWrap.<Void>instance().ok();
    }

    /**
     * 查询用户详情
     *
     * @return
     */
    @GetMapping("/getUserInfo/{userId}")
    public ResponseWrap<UserInfo> getUserInfo(@PathVariable("userId") String userId) {
        return ResponseWrap.<UserInfo>instance().ok(userInfoService.getById(userId));
    }

    /**
     * 修改用户信息
     *
     * @return
     */
    @PostMapping("/updateUser")
    public ResponseWrap<Boolean> updateUser(@RequestBody UserInfo userInfo) {
        return ResponseWrap.<Boolean>instance().ok(userInfoService.updateById(userInfo));
    }

}
