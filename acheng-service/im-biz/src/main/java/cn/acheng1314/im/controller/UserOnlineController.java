package cn.acheng1314.im.controller;

import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.im.handler.user.UserOnlineHandler;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 用户上下线控制器
 */
@RestController
@RequestMapping("userOnline")
public class UserOnlineController {

    @Autowired
    private UserOnlineHandler userOnlineHandler;

    /**
     * 用户上线
     *
     * @return
     */
    @GetMapping("/online/{userId}/{clientType}")
    public ResponseWrap<Void> online(@PathVariable("userId") String userId, @PathVariable("clientType") String clientType) {
        userOnlineHandler.online(userId, clientType);
        return ResponseWrap.<Void>instance().ok();
    }

    /**
     * 用户下线
     *
     * @return
     */
    @GetMapping("/offline/{userId}/{clientType}")
    public ResponseWrap<Void> offline(@PathVariable("userId") String userId, @PathVariable("clientType") String clientType) {
        userOnlineHandler.offline(userId, clientType);
        return ResponseWrap.<Void>instance().ok();
    }

}
