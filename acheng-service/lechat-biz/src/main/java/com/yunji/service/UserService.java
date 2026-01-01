package com.yunji.service;

import acheng1314.cn.exceptions.NotFoundException;
import cn.acheng1314.sms.enums.SMSTypeCodeEnum;
import com.yunji.dto.SearchDto;
import com.yunji.dto.UserInfoDto;

/**
 * 用户服务
 */
public interface UserService {

    String slat = "yunji";

    /*用户注册*/
    <T> T userRegister(String country, String countryCode, String phone, String code, String password, String deviceId);

    /*验证码验证*/
    boolean verifyCode(String mobileNumber, String code, SMSTypeCodeEnum smsTypeCodeEnum);

    /*验证手机号是否已注册*/
    boolean verifyLoginName(String loginName);

    //手机号验证码注册
    //第三方登录注册


    /*用户登录*/
    //邮箱、用户名密码
    <T> T userLogin(String phone, String password, String deviceId);

    //appid,appkey
    //手机验证码
    <T> T userLoginByCode(String phone, String code, String deviceId) throws NotFoundException;
    //第三方微信登录
    //第三方QQ登录
    //第三方微博登录


    //用户退出登录
    boolean userLoginOut(String token);

    //用户注销
    boolean userCancel(String token);

    //获取用户信息
    <T> T getUserInfo(String token);

    <T> T getUserInfoByMemberUid(String memberUid);

    <T> T searchUser(SearchDto dto);

    //用户绑定完善信息(用户真实名称)
    //修改用户信息
    boolean modifyMemberInfo(UserInfoDto dto);

    boolean modifyNick(UserInfoDto dto);

    //用户修改密码
    boolean modifyLoginPassword(String token, String phone, String code, String password);

    boolean modifyLoginPassword(String token, String oldPassword, String newPassword);

    //用户忘记密码
    boolean resetLoginPassword(String phone, String code, String password);

    boolean modifyHeadImage(UserInfoDto infoDto);

    //更换手机号

}
