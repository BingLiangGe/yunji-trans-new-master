package cn.acheng1314.user.controller;

import acheng1314.cn.exceptions.AuthException;
import acheng1314.cn.exceptions.ValidFailedException;
import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.push.dto.SmsCodeDTO;
import cn.acheng1314.push.feign.RemotePushApi;
import cn.acheng1314.user.dto.*;
import cn.acheng1314.user.entity.CloudManagerUser;
import cn.acheng1314.user.service.ICloudManagerUserService;
import cn.acheng1314.user.vo.CloudManagerWeChatVO;
import cn.acheng1314.user.vo.LoginVO;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import lombok.SneakyThrows;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@RestController
@RequestMapping("cloud/manager/user")
public class CloudManagerUserController {

    @Autowired
    private ICloudManagerUserService cloudManagerUserService;

    @Autowired
    private RemotePushApi remotePushApi;

    @PostMapping("login")
    public ResponseWrap<CloudManagerUser> login(@RequestBody CloudManagerUserDTO dto) {
        return cloudManagerUserService.login(dto);
    }

    @PostMapping("getById")
    public ResponseWrap<CloudManagerUser> getById(@RequestBody CloudManagerUserDTO dto) {
        return ResponseWrap.<CloudManagerUser>instance().wrap(cloudManagerUserService.getById(dto.getId()), "成功");
    }

    @PostMapping("getByUserAccount")
    public ResponseWrap<CloudManagerUser> getByUserAccount(@RequestBody CloudManagerUserDTO dto) {
        return ResponseWrap.<CloudManagerUser>instance().wrap(cloudManagerUserService.getByUserAccount(dto), "成功");
    }

    @PostMapping("checkCode")
    public ResponseWrap<Void> checkCode(@RequestBody CloudManagerUserCheckDTO dto) {
        String code = validatedCode(dto.getUserAccount(), dto.getType());
        if (StringUtils.isBlank(code)) {
            return ResponseWrap.<Void>instance().initHttpCode(HttpStatus.BAD_REQUEST, "验证码不正确");
        }
        if (!code.equals(dto.getCode())) {
            return ResponseWrap.<Void>instance().initHttpCode(HttpStatus.BAD_REQUEST, "验证码不正确");
        }
        return ResponseWrap.<Void>instance().ok();
    }

    @PostMapping("modifyPassword")
    public ResponseWrap<Void> modifyPassword(@RequestBody CloudManagerUserModifyPasswordDTO dto) {
        //这个接口直接更改密码，请自行处理业务
        cloudManagerUserService.modifyPasswordByCode(dto);
        return ResponseWrap.<Void>instance().ok();
    }

    @PostMapping("modifyUserInfo")
    public ResponseWrap<Void> modifyUserInfo(@RequestBody CloudManagerUserInfoModifyDTO dto) {
        cloudManagerUserService.update(Wrappers.<CloudManagerUser>lambdaUpdate()
                .eq(CloudManagerUser::getUserAccount, dto.getUserAccount())
                .set(StringUtils.isNotBlank(dto.getHeadImgUrl()), CloudManagerUser::getHeadImgUrl, dto.getHeadImgUrl())
                .set(StringUtils.isNotBlank(dto.getUserName()), CloudManagerUser::getUsername, dto.getUserName()));
        return ResponseWrap.<Void>instance().initHttpCode(HttpStatus.OK, "成功");
    }

    @PostMapping("modifyMobile")
    public ResponseWrap<Void> modifyMobile(@RequestBody CloudManagerUserModifyMobileDTO dto) throws ValidFailedException {
        CloudManagerUser cloudManagerUser = cloudManagerUserService.getOne(Wrappers.<CloudManagerUser>lambdaQuery().eq(CloudManagerUser::getUserAccount, dto.getOldMobile()));

        CloudManagerUser newUser = cloudManagerUserService.getOne(Wrappers.<CloudManagerUser>lambdaQuery().eq(CloudManagerUser::getUserAccount, dto.getNewMobile()));
        if (null == cloudManagerUser) {
            throw new ValidFailedException("账号不存在");
        }

        if (null != newUser) {
            throw new ValidFailedException("新手机号已经注册");
        }

        cloudManagerUserService.modifyUserAccount(dto);
        return ResponseWrap.<Void>instance().ok();
    }

    @GetMapping("/getWeChat/{userId}")
    public ResponseWrap<CloudManagerWeChatVO> getWeChat(@PathVariable("userId") String userId) {
        CloudManagerUser managerUser = cloudManagerUserService.getById(userId);
        if (null == managerUser) {
            return ResponseWrap.<CloudManagerWeChatVO>instance().initHttpCode(HttpStatus.BAD_REQUEST, "用户不存在");
        }
        CloudManagerWeChatVO build = CloudManagerWeChatVO.builder()
                .openId(managerUser.getOpenId())
                .refreshToken(managerUser.getRefreshToken())
                .userAccount(managerUser.getUserAccount())
                .username(managerUser.getUsername())
                .build();
        return ResponseWrap.<CloudManagerWeChatVO>instance().ok(build);
    }

    @PostMapping("/update/wechatToken")
    public ResponseWrap<Void> updateWeChatToken(@RequestBody WeChatTokenDTO dto) {
        cloudManagerUserService.update(Wrappers.<CloudManagerUser>lambdaUpdate()
                .set(CloudManagerUser::getRefreshToken, dto.getRefreshToken())
                .eq(CloudManagerUser::getId, dto.getUserId())
        );
        return ResponseWrap.<Void>instance().ok();
    }

    @SneakyThrows
    private String validatedCode(String userAccount, Integer type) {
        SmsCodeDTO smsCodeDTO = new SmsCodeDTO();
        smsCodeDTO.setPhone(userAccount);
        smsCodeDTO.setSmsType(type);
        ResponseWrap<String> responseWrap = remotePushApi.getCode(smsCodeDTO);
        if (!Objects.equals(responseWrap.getCode(), HttpStatus.OK.value())) {
            throw new AuthException("验证码已过期");
        }
        return responseWrap.getData();
    }

    /**
     * 获取用户列表
     *
     * @param dto
     * @return
     */
    @PostMapping("getUserPage")
    public ResponseWrap<PageVo<CloudManagerUser>> getUserPage(@RequestBody CloudManagerUserPageDTO dto) {
        return ResponseWrap.<PageVo<CloudManagerUser>>instance().ok(cloudManagerUserService.getPage(dto));
    }

    /**
     * 重置密码
     *
     * @param dto
     * @return
     */
    @PostMapping("resetPassword")
    public ResponseWrap<Void> resetPassword(@RequestBody CloudManagerUserModifyPasswordDTO dto) {
        cloudManagerUserService.resetPassword(dto);
        return ResponseWrap.<Void>instance().ok();
    }

    @GetMapping("getByOpenId/{openId}")
    public ResponseWrap<CloudManagerUser> getByOpenId(@PathVariable("openId") String openId) {
        CloudManagerUser user = cloudManagerUserService.getOne(Wrappers.<CloudManagerUser>lambdaQuery().eq(CloudManagerUser::getOpenId, openId));
        return ResponseWrap.<CloudManagerUser>instance().ok(user);
    }

    @PostMapping("unBindingWeChat")
    public ResponseWrap<Void> unBindingWeChat(@RequestBody WeChatDTO dto) {
        cloudManagerUserService.update(Wrappers.<CloudManagerUser>lambdaUpdate()
                .eq(CloudManagerUser::getOpenId, dto.getOpenId())
                .eq(CloudManagerUser::getId, dto.getUserId())
                .set(CloudManagerUser::getRefreshToken, null)
                .set(CloudManagerUser::getWechatName, null)
                .set(CloudManagerUser::getSex, null)
                .set(CloudManagerUser::getOpenId, null));
        return ResponseWrap.<Void>instance().ok();
    }

    @PostMapping("bindingWeChat")
    public ResponseWrap<Void> bindingWeChat(@RequestBody LoginVO vo) {
        cloudManagerUserService.update(Wrappers.<CloudManagerUser>lambdaUpdate()
                .set(CloudManagerUser::getWechatName, vo.getNickname())
                .set(CloudManagerUser::getHeadImgUrl, vo.getHeadImgUrl())
                .set(CloudManagerUser::getOpenId, vo.getOpenid())
                .set(CloudManagerUser::getSex, vo.getSex())
                .set(CloudManagerUser::getRefreshToken, vo.getRefreshToken())
                .eq(CloudManagerUser::getId, vo.getUserId())
        );
        return ResponseWrap.<Void>instance().ok();
    }

    @GetMapping("updateUserName/{userId}/{userName}")
    public ResponseWrap<Void> updateUserName(@PathVariable("userId") String userId, @PathVariable("userName") String userName){
        cloudManagerUserService.update(Wrappers.<CloudManagerUser>lambdaUpdate()
                .set(CloudManagerUser::getUsername, userName)
                .eq(CloudManagerUser::getId, userId));
        return ResponseWrap.<Void>instance().ok();
    }

}
