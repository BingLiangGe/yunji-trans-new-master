package cn.acheng1314.app.controller;

import acheng1314.cn.exceptions.ValidFailedException;
import acheng1314.cn.model.ResponseWrap;
import acheng1314.cn.util.RedisKeyFormatUtil;
import acheng1314.cn.util.StringUtils;
import acheng1314.cn.util.YunJiPasswordEncoder;
import cn.acheng1314.app.enums.AppDefaultNameEnum;
import cn.acheng1314.app.enums.SecurityCodeEnum;
import cn.acheng1314.app.security.app.authentication.DefaultLogoutSuccessHandler;
import cn.acheng1314.app.security.core.pojo.UserPrincipal;
import cn.acheng1314.app.vo.*;
import cn.acheng1314.push.dto.SmsCodeDTO;
import cn.acheng1314.push.feign.RemotePushApi;
import cn.acheng1314.sms.config.PushConstants;
import cn.acheng1314.sms.enums.SMSTypeCodeEnum;
import cn.acheng1314.trans.entity.TransVipUserInfo;
import cn.acheng1314.trans.feign.RemoteVipUserInfoApi;
import cn.acheng1314.user.dto.*;
import cn.acheng1314.user.entity.CloudManagerUser;
import cn.acheng1314.user.feign.RemoteCloudManagerUserApi;
import cn.acheng1314.user.vo.LoginVO;
import com.alibaba.fastjson.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.InternalAuthenticationServiceException;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@RestController
@RequestMapping("cloud/manager/user")
public class CloudManagerUserController {

    @Autowired
    private RemoteCloudManagerUserApi remoteCloudManagerUserApi;

    @Autowired
    private RemotePushApi remotePushApi;

    @Autowired
    private RedisTemplate<String, String> redisTemplate;

    @Autowired
    private DefaultLogoutSuccessHandler defaultLogoutSuccessHandler;

    @Autowired
    private RemoteVipUserInfoApi remoteVipUserInfoApi;

    /**
     * 获取用户信息
     */
    @RequestMapping("getUserInfo")
    public ResponseWrap<CloudManagerUserVO> getUserInfo(@AuthenticationPrincipal UserPrincipal userPrincipal) {
        CloudManagerUserDTO cloudManagerUserDTO = new CloudManagerUserDTO();
        cloudManagerUserDTO.setUserAccount(userPrincipal.getMobile());
        ResponseWrap<CloudManagerUser> cloudManagerUserResponseWrap = remoteCloudManagerUserApi.getByUserAccount(cloudManagerUserDTO);
        if (!Objects.equals(cloudManagerUserResponseWrap.getCode(), HttpStatus.OK.value())) {
            return ResponseWrap.<CloudManagerUserVO>instance().initHttpCode(HttpStatus.BAD_REQUEST, "用户信息不存在");
        }
        CloudManagerUserVO managerUserVO = new CloudManagerUserVO(cloudManagerUserResponseWrap.getData());
//        ResponseWrap<TransVipUserInfo> vipResponse = remoteVipUserInfoApi.getByUserId(userPrincipal.getUserId());
//        if (vipResponse != null && vipResponse.getData() != null && vipResponse.getData().getIsExpire() == 1){
//            managerUserVO.setHasVip(1);
//            managerUserVO.setExpireTime(vipResponse.getData().getEndTime());
//        }
        return ResponseWrap.<CloudManagerUserVO>instance().ok(managerUserVO);
    }

    @PostMapping("getVipUserInfo")
    public ResponseWrap<TransVipUserInfo> getVipUserInfo(@RequestBody VipUserInfoVO vo) {
        if (StringUtils.isEmpty(vo.getDeviceTag())) {
            vo.setDeviceTag(" ");
        }
        return remoteVipUserInfoApi.getByDeviceTag(vo.getDeviceTag());
    }

    /**
     * 修改用户信息
     */
    @PostMapping("modifyUserInfo")
    public ResponseWrap<Void> modifyUserInfo(@RequestBody CloudManagerUserInfoModifyDTO dto, @AuthenticationPrincipal UserPrincipal userPrincipal) {
        dto.setUserAccount(userPrincipal.getMobile());
        return remoteCloudManagerUserApi.modifyUserInfo(dto);
    }

    /**
     * 修改密码
     */
    @PostMapping("modifyPassword")
    public void modifyPassword(@RequestBody CloudManagerUserModifyPasswordDTO dto, @AuthenticationPrincipal UserPrincipal userPrincipal
            , HttpServletRequest request, HttpServletResponse response) throws IOException, ServletException {
        if (!YunJiPasswordEncoder.encode(dto.getOldPassword()).equals(userPrincipal.getPassword()) && !StringUtils.isEmpty(userPrincipal.getPassword())) {
            throw new ValidFailedException("密码错误");
        }
        dto.setUserAccount(userPrincipal.getMobile());

        if (!StringUtils.isEmpty(dto.getChannelId())) {
            AppDefaultNameEnum defaultNameEnum = AppDefaultNameEnum.getName(dto.getChannelId());
            if (defaultNameEnum != null)
                remoteCloudManagerUserApi.updateUserName(userPrincipal.getUserId(), defaultNameEnum.getName().concat(userPrincipal.getMobile().substring(0, 3) + "****" + userPrincipal.getMobile().substring(userPrincipal.getMobile().length() - 4)));
        }

        ResponseWrap<Void> voidResponseWrap = remoteCloudManagerUserApi.modifyPassword(dto);
        if (voidResponseWrap.getCode().equals(HttpStatus.OK.value())) {
            if (StringUtils.isEmpty(userPrincipal.getPassword())) {
                response.setCharacterEncoding("UTF-8");
                response.setContentType("application/json; charset=utf-8");
                response.setStatus(HttpServletResponse.SC_OK);
                ResponseWrap<Object> wrap = ResponseWrap.instance().initHttpCode(HttpStatus.OK, "修改成功");
                response.getWriter().println(JSONObject.toJSONString(wrap));
                response.getWriter().flush();
                return;
            }
            defaultLogoutSuccessHandler.onLogoutSuccess(request, response, null);
        }
    }

    /**
     * 发送短信验证码
     */
    @PostMapping("sendCode")
    public ResponseWrap<Boolean> sendCode(@RequestBody SmsCodeVO codeVO) {
        Long expire = redisTemplate.getExpire(RedisKeyFormatUtil.generateSmsKey(PushConstants.serviceName, codeVO.getUserAccount(), SMSTypeCodeEnum.getSMSTypeCodeEnum(codeVO.getSmsType()).getCode()));

        //设定60s间隔时间
        if (!Objects.equals(expire, null) && expire > 300 - 60) {
            throw new InternalAuthenticationServiceException("请于60秒后重新获取验证码");
        }
        SmsCodeDTO smsCodeDTO = new SmsCodeDTO();
        smsCodeDTO.setSmsType(codeVO.getSmsType());
        smsCodeDTO.setPhone(codeVO.getUserAccount());
        smsCodeDTO.setCountryCode(codeVO.getCountryCode());
        smsCodeDTO.setCodeSign(codeVO.getCodeSign());
        return remotePushApi.sendSmsCode(smsCodeDTO);
    }

    /**
     * 核对验证码
     */
    @PostMapping("checkCode")
    public ResponseWrap<Void> checkCode(@RequestBody CloudManagerUserCheckDTO dto) {
        return remoteCloudManagerUserApi.checkCode(dto);
    }

    /**
     * 核对验证码并返回安全码
     */
    @PostMapping("checkCodeByUpdate")
    public ResponseWrap<UserCheckCodeVO> checkCodeByUpdate(@RequestBody CloudManagerUserCheckDTO dto) {
        ResponseWrap<Void> responseWrap = remoteCloudManagerUserApi.checkCode(dto);
        if (!Objects.equals(responseWrap.getCode(), HttpStatus.OK.value())) {
            return ResponseWrap.<UserCheckCodeVO>instance().initHttpCode(HttpStatus.BAD_REQUEST, responseWrap.getMsg());
        }
        SecurityCodeEnum codeEnum = SecurityCodeEnum.getByKey(dto.getType());
        if (codeEnum == null) {
            return ResponseWrap.<UserCheckCodeVO>instance().initHttpCode(HttpStatus.BAD_REQUEST, "短信类型不正确");
        }
        return ResponseWrap.<UserCheckCodeVO>instance().ok(checkCodeVO(dto.getUserAccount(), codeEnum));
    }

    /**
     * 修改手机号
     */
    @PostMapping("modifyMobile")
    public ResponseWrap<Void> modifyMobile(@RequestBody CloudManagerUserCheckDTO dto, @AuthenticationPrincipal UserPrincipal userPrincipal,
                                           HttpServletRequest request, HttpServletResponse response) throws IOException, ServletException {

        //校验安全码
        String securityCode = redisTemplate.opsForValue().get(SecurityCodeEnum.MODIFY_MOBILE.getRedisKey().concat(userPrincipal.getMobile()));
        if (!dto.getSecurityCode().equals(securityCode)) {
            return ResponseWrap.<Void>instance().initHttpCode(HttpStatus.BAD_REQUEST, "认证超时，请重新开始");
        }

        //校验验证码
        ResponseWrap<Void> responseWrap = remoteCloudManagerUserApi.checkCode(dto);
        if (!Objects.equals(responseWrap.getCode(), HttpStatus.OK.value())) {
            return ResponseWrap.<Void>instance().initHttpCode(HttpStatus.BAD_REQUEST, "验证码不正确");
        }
        CloudManagerUserModifyMobileDTO cloudManagerUserModifyMobileDTO = new CloudManagerUserModifyMobileDTO();
        cloudManagerUserModifyMobileDTO.setNewMobile(dto.getUserAccount());
        cloudManagerUserModifyMobileDTO.setOldMobile(userPrincipal.getMobile());
        ResponseWrap<Void> voidResponseWrap = remoteCloudManagerUserApi.modifyMobile(cloudManagerUserModifyMobileDTO);
        if (Objects.equals(voidResponseWrap.getCode(), HttpStatus.OK.value())) {
            redisTemplate.delete(RedisKeyFormatUtil.generateSmsKey(PushConstants.serviceName, dto.getUserAccount(), SMSTypeCodeEnum.getSMSTypeCodeEnum(dto.getType()).getCode()));
            redisTemplate.delete(SecurityCodeEnum.MODIFY_MOBILE.getRedisKey().concat(dto.getUserAccount()));
            //登出
            defaultLogoutSuccessHandler.onLogoutSuccess(request, response, null);
        } else {
            return voidResponseWrap;
        }
        return ResponseWrap.<Void>instance().initHttpCode(HttpStatus.BAD_REQUEST, "操作异常");
    }


    /**
     * 修改密码
     */
    @PostMapping("modifyPasswordByCode")
    public ResponseWrap<Void> modifyPasswordByCode(@RequestBody CloudManagerUserModifyPasswordDTO dto,
                                                   HttpServletRequest request, HttpServletResponse response) throws IOException, ServletException {
//        CloudManagerUserCheckDTO cloudManagerUserCheckDTO = new CloudManagerUserCheckDTO();
//        cloudManagerUserCheckDTO.setUserAccount(dto.getUserAccount());
//        cloudManagerUserCheckDTO.setCode(dto.getCode());
//        cloudManagerUserCheckDTO.setType(dto.getType());
//        ResponseWrap<Void> booleanResponseWrap = remoteCloudManagerUserApi.checkCode(cloudManagerUserCheckDTO);
//        if (!Objects.equals(booleanResponseWrap.getCode(), HttpStatus.OK.value())) {
//            return ResponseWrap.<Void>instance().initHttpCode(HttpStatus.BAD_REQUEST, booleanResponseWrap.getMsg());
//        }
        String securityCode = redisTemplate.opsForValue().get(SecurityCodeEnum.MODIFY_PASSWORD.getRedisKey().concat(dto.getUserAccount()));
        if (!dto.getSecurityCode().equals(securityCode)) {
            return ResponseWrap.<Void>instance().initHttpCode(HttpStatus.BAD_REQUEST, "认证超时，请重新开始");
        }
        ResponseWrap<Void> modifyPasswordResponse = remoteCloudManagerUserApi.modifyPassword(dto);
        if (modifyPasswordResponse.getCode().equals(HttpStatus.OK.value())) {
            //手动清除缓存
            redisTemplate.delete(RedisKeyFormatUtil.generateSmsKey(PushConstants.serviceName, dto.getUserAccount(), SMSTypeCodeEnum.getSMSTypeCodeEnum(dto.getType()).getCode()));
            redisTemplate.delete(SecurityCodeEnum.MODIFY_PASSWORD.getRedisKey().concat(dto.getUserAccount()));
            //登出
            defaultLogoutSuccessHandler.onLogoutSuccess(request, response, null);
        } else {
            return modifyPasswordResponse;
        }
        return ResponseWrap.<Void>instance().initHttpCode(HttpStatus.BAD_REQUEST, "操作异常");
    }

    @PostMapping("checkOpenId")
    public ResponseWrap<Boolean> checkOpenId(@RequestBody OpenIdVO vo) {
        ResponseWrap<CloudManagerUser> responseWrap = remoteCloudManagerUserApi.getByOpenId(vo.getOpenId());
        CloudManagerUser data = responseWrap.getData();
        if (null == data) {
            return ResponseWrap.<Boolean>instance().ok(Boolean.FALSE);
        }
        return ResponseWrap.<Boolean>instance().ok(Boolean.TRUE);
    }

    @PostMapping("unBindingWeChat")
    public ResponseWrap<Void> unBindingWeChat(@RequestBody WeChatDTO dto, @AuthenticationPrincipal UserPrincipal userPrincipal) {
        dto.setUserId(userPrincipal.getUserId());
        return remoteCloudManagerUserApi.unBindingWeChat(dto);
    }

    @PostMapping("bindingWeChat")
    public ResponseWrap<Void> bindingWeChat(@RequestBody LoginVO vo, @AuthenticationPrincipal UserPrincipal userPrincipal) {
        vo.setUserId(userPrincipal.getUserId());
        return remoteCloudManagerUserApi.bindingWeChat(vo);
    }


    private UserCheckCodeVO checkCodeVO(String mobile, SecurityCodeEnum securityCodeEnum) {
        String securityCode = UUID.randomUUID().toString().replace("-", "");
        redisTemplate.opsForValue().set(securityCodeEnum.getRedisKey().concat(mobile), securityCode, 10 * 60L, TimeUnit.SECONDS);
        UserCheckCodeVO userCheckCodeVO = new UserCheckCodeVO();
        userCheckCodeVO.setSecurityCode(securityCode);
        userCheckCodeVO.setStatus(true);
        return userCheckCodeVO;
    }

}
