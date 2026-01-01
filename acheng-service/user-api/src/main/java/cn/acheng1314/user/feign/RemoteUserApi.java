package cn.acheng1314.user.feign;

import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.user.dto.*;
import cn.acheng1314.user.entity.User;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.List;

/**
 * 用户服务
 */
@FeignClient(contextId = "remoteUserService", value = "acheng-user")
public interface RemoteUserApi {

    @PostMapping("/user/login")
    @ResponseBody
    ResponseWrap<User> login(@RequestBody UserLoginDTO dto);

    @PostMapping(value = "/user/register")
    ResponseWrap register(@RequestBody UserRegisterDTO dto);

    @PostMapping("/user/list")
    ResponseWrap list(@RequestBody UserListDTO dto);

    @PostMapping(value = "/user/listUserByIds")
    ResponseWrap<List<User>> listUserByIds(@RequestBody UserListByIdsDTO dto);

    @PostMapping("/user/getUserById")
    ResponseWrap<User> getUserById(@RequestBody UserQueryDTO dto);

    @PostMapping(value = "/user/getUserByMobile")
    ResponseWrap<User> getUserByMobile(@RequestBody UserQueryDTO dto);

    @PostMapping(value = "/user/delete")
    ResponseWrap delete(@RequestBody UserDeleteDTO dto);

    @PostMapping(value = "/user/update")
    ResponseWrap update(@RequestBody UserEditDTO dto);

    @PostMapping(value = "/user/resetPassword")
    ResponseWrap resetPassword(@RequestBody UserResetPasswordDTO dto);

    @PostMapping(value = "/user/autoRegister")
    ResponseWrap<User> autoRegister(@RequestBody UserAutoRegisterDTO dto);


}
