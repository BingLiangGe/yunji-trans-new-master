package cn.acheng1314.user.feign;

import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.user.dto.*;
import cn.acheng1314.user.entity.CloudManagerUser;
import cn.acheng1314.user.vo.CloudManagerWeChatVO;
import cn.acheng1314.user.vo.LoginVO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(contextId = "remoteCloudManagerApi", value = "acheng-user")
public interface RemoteCloudManagerUserApi {

    @PostMapping("cloud/manager/user/login")
    ResponseWrap<CloudManagerUser> login(@RequestBody CloudManagerUserDTO dto);

    @PostMapping("cloud/manager/user/getById")
    ResponseWrap<CloudManagerUser> getById(@RequestBody CloudManagerUserDTO dto);

    @PostMapping("cloud/manager/user/getByUserAccount")
    ResponseWrap<CloudManagerUser> getByUserAccount(@RequestBody CloudManagerUserDTO dto);

    @PostMapping("cloud/manager/user/checkCode")
    ResponseWrap<Void> checkCode(@RequestBody CloudManagerUserCheckDTO dto);

    @PostMapping("cloud/manager/user/modifyPassword")
    ResponseWrap<Void> modifyPassword(@RequestBody CloudManagerUserModifyPasswordDTO dto);

    @PostMapping("cloud/manager/user/modifyUserInfo")
    ResponseWrap<Void> modifyUserInfo(@RequestBody CloudManagerUserInfoModifyDTO dto);

    @PostMapping("cloud/manager/user/modifyMobile")
    ResponseWrap<Void> modifyMobile(@RequestBody CloudManagerUserModifyMobileDTO dto);

    @GetMapping("cloud/manager/user/getWeChat/{userId}")
    ResponseWrap<CloudManagerWeChatVO> getWeChat(@PathVariable("userId") String userId);

    @PostMapping("cloud/manager/user/update/wechatToken")
    ResponseWrap<Void> updateWeChatToken(@RequestBody WeChatTokenDTO dto);

    @GetMapping("cloud/manager/user/getByOpenId/{openId}")
    ResponseWrap<CloudManagerUser> getByOpenId(@PathVariable("openId") String openId);

    @PostMapping("cloud/manager/user/unBindingWeChat")
    ResponseWrap<Void> unBindingWeChat(@RequestBody WeChatDTO dto);

    @PostMapping("cloud/manager/user/bindingWeChat")
    ResponseWrap<Void> bindingWeChat(@RequestBody LoginVO vo);

    @GetMapping("cloud/manager/user/updateUserName/{userId}/{userName}")
    public ResponseWrap<Void> updateUserName(@PathVariable("userId") String userId, @PathVariable("userName") String userName);
}
