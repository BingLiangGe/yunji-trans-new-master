package cn.acheng1314.im.service.impl;

import acheng1314.cn.util.SnowFlake;
import cn.acheng1314.im.dto.UserInfoDTO;
import cn.acheng1314.im.entity.UserExtInfo;
import cn.acheng1314.im.entity.UserInfo;
import cn.acheng1314.im.mapper.UserInfoMapper;
import cn.acheng1314.im.service.IUserExtInfoService;
import cn.acheng1314.im.service.IUserInfoService;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class UserInfoServiceImpl extends ServiceImpl<UserInfoMapper, UserInfo> implements IUserInfoService {

    @Autowired
    private IUserExtInfoService userExtInfoService;

    @Override
    public UserInfo getInfoByAccount(String account){
        return this.getOne(Wrappers.<UserInfo>lambdaQuery().eq(UserInfo::getAccount, account));
    }

    @Override
    public void register(UserInfoDTO dto) {
        UserInfo userInfo = new UserInfo();
        BeanUtils.copyProperties(dto, userInfo);
        this.save(userInfo);
        UserExtInfo userExtInfo = new UserExtInfo();
        userExtInfo.setId(SnowFlake.nextId() + "");
        userExtInfo.setUserId(dto.getId());
        userExtInfo.setHeadPicUrl(dto.getHeadPicUrl());
        userExtInfo.setSignature(dto.getNickName());
        userExtInfoService.save(userExtInfo);
    }
}
