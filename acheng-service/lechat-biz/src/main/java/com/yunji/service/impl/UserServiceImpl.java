package com.yunji.service.impl;

import acheng1314.cn.exceptions.NotFoundException;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.push.dto.SmsCodeDTO;
import cn.acheng1314.push.feign.RemotePushApi;
import cn.acheng1314.sms.enums.SMSTypeCodeEnum;
import com.yunji.common.base.BaseService;
import com.yunji.common.exception.BindApiException;
import com.yunji.dto.ImUserDto;
import com.yunji.dto.SearchDto;
import com.yunji.dto.UserInfoDto;
import com.yunji.enums.AuthCodeEnum;
import com.yunji.enums.UserEnum;
import com.yunji.mapper.*;
import com.yunji.model.*;
import com.yunji.service.UserService;
import com.yunji.utils.MD5;
import com.yunji.utils.ResultUtil;
import com.yunji.utils.SnowflakeIdWorker;
import com.yunji.utils.TokenUtils;
import com.yunji.vo.ImRegVo;
import com.yunji.vo.InfoVo;
import com.yunji.vo.UserInfoVo;
import com.yunji.vo.UserVo;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Service
@Slf4j
@AllArgsConstructor
public class UserServiceImpl extends BaseService implements UserService {


    private final UserMemberMapper userMemberMapper;

    private final UserLoginMapper userLoginMapper;

    private final UserCancelMapper userCancelMapper;

    private final UserLoginRelationMapper userLoginRelationMapper;
    //	@Autowired
//	private ImUserCreateClient imUserCreateClient;
    @Autowired
    private final ImRegService imRegService;

    private final ImFriendMapper imFriendMapper;

    @Autowired
    private final RemotePushApi remotePushApi;

    private static final String DEFAULT_NICK_NAME_PREFIX = "YJ";

    @Override
    @Transactional
    public <T> T userRegister(String country, String countryCode, String phone, String code, String password, String deviceId) {
        //1. 验证码是否正确有效
        boolean vcode = verifyCode(phone, code, SMSTypeCodeEnum.REGISTER);
        if (!vcode) {
            throw new BindApiException(AuthCodeEnum.ERROR.getCode(), AuthCodeEnum.ERROR.getMessage());
        }
        InfoVo info = new InfoVo();

        SnowflakeIdWorker idWorker = new SnowflakeIdWorker(0, 0);

        String openId = Long.toString(idWorker.nextId());

        //通过手机去查询是否存在登录账号
        UserLogin userLogin = userLoginMapper.selectUserByLoginName(phone);
        String token = null;
        String name = phone.substring(phone.length() - 4);
        name = DEFAULT_NICK_NAME_PREFIX + name;
        if (null == userLogin) {
            long memberuid = idWorker.nextId();
            String memberUuid = Long.toString(memberuid);
            ImUserDto dto = new ImUserDto();
            dto.setMemberUid(memberUuid);
            dto.setAccid(memberUuid);
            dto.setName(name);
            dto.setIcon(defaultHeaderImage);
            ImRegVo regVo = imRegService.registerImUser(dto);

            if (regVo != null && regVo.getCode() == 200) {

                ImReg imReg = new ImReg();
                imReg.setAccId(regVo.getInfo().getAccid());
                imReg.setMemberUuid(memberUuid);
                imReg.setName(regVo.getInfo().getName());
                imReg.setToken(regVo.getInfo().getToken());
                info.setImReg(imReg);

                //用户账号不存在，需创建初始化用户信息与用户登录账号
                //1、创建用户信息
                UserMember member = new UserMember();

                member.setUserMobile(phone);


                member.setMemberUid(memberUuid);
                member.setCountryCode(countryCode);
                member.setCountryName(country);
                member.setNickName(name);//

                member.setHeadImage(defaultHeaderImage);//默认头像
                userMemberMapper.insertSelective(member);


                //2、创建用户登录账号
                userLogin = new UserLogin();

                userLogin.setBindingFlag(1);
                userLogin.setMemberId(member.getId());
                userLogin.setLoginName(phone);
                String pwd = MD5.MD5Encode(slat + password);
                userLogin.setLoginPwd(pwd);
                long loginUuid = idWorker.nextId();
                String loginUid = Long.toString(loginUuid);
                userLogin.setLoginUuid(loginUid);
                userLogin.setOpenId(openId);
                userLogin.setUnionId(openId);
                userLogin.setDeviceId(deviceId);
                userLogin.setAcountType(1);
                userLogin.setMemberUid(memberUuid);


                //与设备翻译产生产系要注意，要更改需要更改认证逻辑
                token = TokenUtils.createJwtToken(phone);

                userLoginMapper.insertSelective(userLogin);

                info.setAcountType(userLogin.getAcountType());
                info.setLocked(userLogin.getLockedFlag());
                info.setBinding(userLogin.getBindingFlag());
                info.setMemberId(member.getMemberUid());
                info.setHeadImg(member.getHeadImage());
                info.setCountry(member.getCountryName());
                info.setCountryCode(member.getCountryCode());
                info.setStatus(member.getUserStatus());
                info.setToken(token);
                info.setNick(member.getNickName());

                UserLoginRelation relation = userLoginRelationMapper.selectByLoginUuid(loginUid);
                if (relation == null) {
                    relation = new UserLoginRelation();
                    relation.setBindType(1);
                    relation.setLoginUuid(loginUid);
                    relation.setMemberUid(memberUuid);
                    userLoginRelationMapper.insertSelective(relation);
                }
            } else {
                throw new BindApiException(UserEnum.REG_ERROR.getCode(), UserEnum.REG_ERROR.getMessage());
            }


        } else {

            //用户存在
            //通过账号绑定的用户Id取用户信息
            throw new BindApiException(UserEnum.REG_EXISTS_ERROR.getCode(), UserEnum.REG_EXISTS_ERROR.getMessage());
        }


        //产生token

        UserVo userVo = new UserVo();
        BeanUtils.copyProperties(userLogin, userVo);
//		        this.setValue(deviceId, token, 60, TimeUnit.DAYS);
        this.setValue(phone, token, 60, TimeUnit.DAYS);
        this.setValue(token, userVo, 60, TimeUnit.DAYS);

        return (T) ResultUtil.success(token, info);

    }

    @Override
    public boolean verifyCode(String mobileNumber, String code, SMSTypeCodeEnum smsTypeCodeEnum) {
        SmsCodeDTO smsCodeDTO = new SmsCodeDTO();
        smsCodeDTO.setPhone(mobileNumber);
        smsCodeDTO.setSmsType(smsTypeCodeEnum.getKey());
        ResponseWrap<String> result = remotePushApi.getCode(smsCodeDTO);
        if (result != null && result.getCode().equals(HttpStatus.OK.value())) {
            String codeSession = result.getData();
            return code.equals(codeSession);
        }
        return false;


    }

    @Override
    public boolean verifyLoginName(String loginName) {
//		UserLogin user=userLoginManager.selectUserByLoginName(loginName);

        String openId = "";

        openId = MD5.MD5Encode(loginName);
        UserLogin user = userLoginMapper.selectUserByOpenId(openId);
        return user != null;
    }

    @Override
    public <T> T userLogin(String phone, String password, String deviceId) {
        String pwd = MD5.MD5Encode(slat + password);
        UserLogin user = userLoginMapper.selectUserByLoginNamePassword(phone, pwd);
        if (user == null) {
            log.info("用户不存在,或用户名密码错误");
            throw new BindApiException(UserEnum.LOGIN_ERROR.getCode(), UserEnum.LOGIN_ERROR.getMessage());
        }
        if (!deviceId.equals(user.getDeviceId())) {
            log.info("用户更换登录设备,原设备号{},新设备号{}", user.getDeviceId(), deviceId);
            //修改设备信息
            user.setDeviceId(deviceId);
            userLoginMapper.updateByPrimaryKeySelective(user);
            //记录用户设备信息


        }
        UserVo userVo = new UserVo();
        BeanUtils.copyProperties(user, userVo);
        String token = TokenUtils.createJwtToken(String.valueOf(phone));
        log.info("创建token={}", token);
        this.setValue(phone, token, 60, TimeUnit.DAYS);
        this.setValue(token, userVo, 60, TimeUnit.DAYS);

        InfoVo info = new InfoVo();
//			Map map=new HashMap();
        if (null != user) {
            info.setAcountType(user.getAcountType());
            info.setLocked(user.getLockedFlag());
            info.setBinding(user.getBindingFlag());
            info.setUserMobile(user.getLoginName());
            UserMember member = userMemberMapper.selectByPrimaryKey(user.getMemberId());
            if (null != member) {
                info.setMemberId(member.getMemberUid());
                info.setHeadImg(member.getHeadImage());
                info.setCountry(member.getCountryName());
                info.setCountryCode(member.getCountryCode());
                info.setStatus(member.getUserStatus());
                info.setToken(token);
                info.setNick(member.getNickName());
                ImReg imReg = imRegService.selectByMemberUuid(member.getMemberUid());
                info.setImReg(imReg);
            }
        }

        return (T) ResultUtil.success(token, info);
    }

    @Override
    public boolean userLoginOut(String token) {

        UserInfoVo user = this.getUserInfo(token);
        if (null != user) {
            this.deleteKey(token);
//				return true;
        }
        return true;
    }

    @Override
    @Transactional
    public boolean userCancel(String token) {

        UserVo user = this.getUserInfo(token);
        if (null != user) {
            int count = userLoginMapper.deleteByPrimaryKey(user.getId());
            if (count > 0) {
                UserCancel uc = new UserCancel();
                BeanUtils.copyProperties(user, uc);
                userCancelMapper.insertSelective(uc);
                userMemberMapper.deleteByPrimaryKey(user.getMemberId());
                this.deleteKey(token);
                return true;
            }
        }
        return false;
    }

    @Override
    public <T> T getUserInfo(String token) {
        if (StringUtils.isEmpty(token)) {
            throw new BindApiException(UserEnum.TOKEN_IS_NULL.getCode(), UserEnum.TOKEN_IS_NULL.getMessage());
        }
        UserVo user = (UserVo) this.getValue(token);

        UserInfoVo userInfo = new UserInfoVo();

        if (null != user) {

            UserMember member = userMemberMapper.selectByPrimaryKey(user.getMemberId());
            if (null != member) {
                userInfo.setMemberId(member.getMemberUid());
                userInfo.setHeadImg(member.getHeadImage());
                userInfo.setCountry(member.getCountryName());
                userInfo.setCountryCode(member.getCountryCode());
                userInfo.setUserMobile(member.getUserMobile());
                userInfo.setNick(member.getNickName());

//				ResponseEntity<ImReg> imReg=imUserCreateClient.getRegInfo(member.getMemberUid());
//				info.setImReg(imReg.getBody());
            }
        }

        return (T) userInfo;
    }

    @Override
    public <T> T userLoginByCode(String phone, String code, String deviceId) throws NotFoundException {
        //1. 验证码是否正确有效
        boolean vcode = verifyCode(phone, code, SMSTypeCodeEnum.LOGIN);
        if (!vcode) {
            throw new BindApiException(AuthCodeEnum.ERROR.getCode(), AuthCodeEnum.ERROR.getMessage());
        }
        SnowflakeIdWorker idWorker = new SnowflakeIdWorker(0, 0);
        //手机号进行加密
        String openId = Long.toString(idWorker.nextId());
        //通过手机去查询是否存在用户
        UserLogin user = userLoginMapper.selectUserByLoginName(phone);
        String token = null;
        if (null == user) {

//            throw new NotFoundException("用户未注册");

            //用户账号不存在，需创建初始化用户信息与用户登录账号
            //1、创建用户信息

            //用户账号不存在，需创建初始化用户信息与用户登录账号
            //1、创建用户信息
            UserMember member = new UserMember();

            member.setUserMobile(phone);
            long memberuid = idWorker.nextId();
            member.setMemberUid(Long.toString(memberuid));
            userMemberMapper.insertSelective(member);


            //2、创建用户登录账号
            user = new UserLogin();

            user.setBindingFlag(1);
            user.setMemberId(member.getId());
            user.setLoginName(phone);
            String pwd = MD5.MD5Encode(slat + "123456");
            user.setLoginPwd(pwd);
            long loginUuid = idWorker.nextId();
            user.setLoginUuid(Long.toString(loginUuid));
            user.setOpenId(openId);
            user.setUnionId(openId);
            user.setDeviceId(deviceId);
            user.setAcountType(1);
            user.setMemberUid(Long.toString(memberuid));

            userLoginMapper.insertSelective(user);
        }
        UserVo userVo = new UserVo();
        BeanUtils.copyProperties(user, userVo);
        //产生token
        token = TokenUtils.createJwtToken(String.valueOf(phone));
        this.setValue(phone, token, 60, TimeUnit.DAYS);
        this.setValue(token, userVo, 60, TimeUnit.DAYS);

        InfoVo info = new InfoVo();
//			Map map=new HashMap();
        if (null != user) {
            info.setAcountType(user.getAcountType());
            info.setLocked(user.getLockedFlag());
            info.setBinding(user.getBindingFlag());
            info.setUserMobile(user.getLoginName());
            UserMember member = userMemberMapper.selectByPrimaryKey(user.getMemberId());
            if (null != member) {
                info.setMemberId(member.getMemberUid());
                info.setHeadImg(member.getHeadImage());
                info.setCountry(member.getCountryName());
                info.setCountryCode(member.getCountryCode());
                info.setStatus(member.getUserStatus());
                info.setToken(token);
                info.setNick(member.getNickName());
                ImReg imReg = imRegService.selectByMemberUuid(member.getMemberUid());
                info.setImReg(imReg);
            }
        }
        return (T) ResultUtil.success(token, info);
    }

    @Override
    public boolean modifyMemberInfo(UserInfoDto dto) {

        UserInfoVo user = this.getUserInfo(dto.getToken());
        if (null != user) {
            UserMember member = userMemberMapper.selectOneByMemberUid(user.getMemberId());
            boolean result = false;
            boolean result2 = false;
            if (null != member) {
                member.setNickName(dto.getNick());
                int count = userMemberMapper.updateByPrimaryKeySelective(member);
                result = count > 0;
            }
            ImReg imReg = imRegService.selectByMemberUuid(user.getMemberId());
            if (null != imReg) {
                imReg.setName(dto.getNick());
                int count2 = imRegService.updateByPrimaryKeySelective(imReg);
                result2 = count2 > 0;
            }
            return (result && result2);
        }
        return false;
    }

    @Override
    public boolean modifyHeadImage(UserInfoDto infoDto) {
        UserInfoVo user = this.getUserInfo(infoDto.getToken());
        if (null != user) {
            UserMember member = userMemberMapper.selectOneByMemberUid(user.getMemberId());
            if (null != member) {
                member.setHeadImage(infoDto.getHeadImage());
                int count = userMemberMapper.updateByPrimaryKeySelective(member);
                return count > 0;
            }
        }
        return false;
    }

    @Override
    public boolean modifyLoginPassword(String token, String phone, String code, String password) {

        //1. 验证码是否正确有效
        boolean vcode = verifyCode(phone, code, SMSTypeCodeEnum.UPDATE_PASSWORD);
        if (!vcode) {
            throw new BindApiException(AuthCodeEnum.ERROR.getCode(), AuthCodeEnum.ERROR.getMessage());
        }

        UserVo user = this.getUserInfo(token);
        if (null != user && phone.equals(user.getLoginName())) {

            UserLogin userLogin = userLoginMapper.selectByPrimaryKey(user.getId());

            if (null != userLogin) {
                String pwd = MD5.MD5Encode(slat + password);
                userLogin.setLoginPwd(pwd);
                int count = userLoginMapper.updateByPrimaryKeySelective(userLogin);
                return count > 0;
            }
        }

        return false;
    }

    @Override
    public boolean modifyNick(UserInfoDto dto) {
        UserVo user = this.getUserInfo(dto.getToken());
        if (null != user) {
            UserMember member = userMemberMapper.selectByPrimaryKey(user.getMemberId());
            if (null != member) {
                member.setNickName(dto.getNick());
                int count = userMemberMapper.updateByPrimaryKeySelective(member);
                return count > 0;
            }
        }
        return false;
    }

    @Override
    public boolean modifyLoginPassword(String token, String oldPassword, String newPassword) {
        UserVo user = this.getUserInfo(token);
        if (null != user) {

            UserLogin userLogin = userLoginMapper.selectByPrimaryKey(user.getId());

            if (null != userLogin) {
                String oldPwd = MD5.MD5Encode(slat + oldPassword);
                if (oldPwd.equals(userLogin.getLoginPwd())) {
                    String pwd = MD5.MD5Encode(slat + newPassword);
                    userLogin.setLoginPwd(pwd);
                    int count = userLoginMapper.updateByPrimaryKeySelective(userLogin);
                    return count > 0;
                } else {
                    return false;
                }


            }

        }
        return false;
    }

    @Override
    public boolean resetLoginPassword(String phone, String code, String password) {
        //1. 验证码是否正确有效
        boolean vcode = verifyCode(phone, code, SMSTypeCodeEnum.RESET_PASSWORD);
        if (!vcode) {
            throw new BindApiException(AuthCodeEnum.ERROR.getCode(), AuthCodeEnum.ERROR.getMessage());
        }
        UserLogin userLogin = userLoginMapper.selectUserByLoginName(phone);
        if (userLogin != null) {

            String pwd = MD5.MD5Encode(slat + password);
            userLogin.setLoginPwd(pwd);
            int count = userLoginMapper.updateByPrimaryKeySelective(userLogin);
            return count > 0;

        } else {
            throw new BindApiException(UserEnum.USER_NOT_EXISTS.getCode(), UserEnum.USER_NOT_EXISTS.getMessage());
        }

    }


    @Override
    public <T> T getUserInfoByMemberUid(String memberUid) {
        if (StringUtils.isEmpty(memberUid)) {
            throw new BindApiException(UserEnum.ID_IS_NULL.getCode(), UserEnum.ID_IS_NULL.getMessage());
        }

        UserInfoVo userInfo = new UserInfoVo();
        UserMember member = userMemberMapper.selectOneByMemberUid(memberUid);
        if (null != member) {
            userInfo.setMemberId(member.getMemberUid());
            userInfo.setHeadImg(member.getHeadImage());
            userInfo.setCountry(member.getCountryName());
            userInfo.setCountryCode(member.getCountryCode());
            userInfo.setUserMobile(member.getUserMobile());
            userInfo.setNick(member.getNickName());

        }
        return (T) userInfo;
    }

    @Override
    public <T> T searchUser(SearchDto dto) {

        Map<String, Object> map = new HashMap<String, Object>();
        map.put("startNo", (dto.getPageNo() - 1) * dto.getPageSize());
        map.put("pageSize", dto.getPageSize() + 1);
        map.put("searchName", dto.getSearchName());
        List<UserMember> memberList = userMemberMapper.searchUser(map);
        List<ImFriend> friendList = imFriendMapper.selectMyAllRelationList(dto.getAccid());
        List<String> friendAccid = new ArrayList<String>();
        Map<String, Object> friendMap = new HashMap<>();
        if (null != friendList && friendList.size() > 0) {

            for (ImFriend friend : friendList) {
                if (dto.getAccid().equals(friend.getAccid())) {
//								friendAccid.add(friend.getFaccid());
                    //此时自己作为请求者
                    friendMap.put(friend.getFaccid(), friend);
                } else {
//								friendAccid.add(friend.getAccid());
                    //此时自己作为被请求者
                    friendMap.put(friend.getAccid(), friend);

                }

            }
        }

        for (UserMember member : memberList) {
            if (friendMap.containsKey(member.getMemberUid())) {
                ImFriend imFriend = (ImFriend) friendMap.get(member.getMemberUid());
                if (imFriend.getType() == 1 || imFriend.getType() == 3) {
                    //如果为 直接加好友 或者 同意加好友 统一设置为好友关系
                    member.setJoinStatus(3);
                } else if (imFriend.getType() == 4) {
                    //如果已拒绝,设置为未添加
                    member.setJoinStatus(1);
                } else {
                    //否则,好友请求中
                    member.setJoinStatus(2);
                }
            } else {
                //没有好友关系,未添加
                member.setJoinStatus(1);
            }
        }
        List<UserInfoVo> infoList = memberList.stream().map(e -> new UserInfoVo(e.getNickName(), e.getHeadImage(), e.getMemberUid(), e.getCountryName(), e.getCountryCode(), e.getUserMobile(), e.getJoinStatus())).collect(Collectors.toList());

        return (T) infoList;
    }

}
