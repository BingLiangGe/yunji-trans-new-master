package cn.acheng1314.user.service.impl;

import acheng1314.cn.exceptions.BusinessException;
import acheng1314.cn.exceptions.ValidFailedException;
import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import acheng1314.cn.util.SnowFlake;
import acheng1314.cn.util.YunJiPasswordEncoder;
import cn.acheng1314.device.dto.CloudManagerDeviceMatchUpdateDTO;
import cn.acheng1314.device.feign.RemoteCloudManagerDeviceApi;
import cn.acheng1314.user.constant.UserConstants;
import cn.acheng1314.user.dto.*;
import cn.acheng1314.user.entity.CloudManagerUser;
import cn.acheng1314.user.entity.UserWalletInfo;
import cn.acheng1314.user.mapper.CloudManagerUserMapper;
import cn.acheng1314.user.service.ICloudManagerUserService;
import cn.acheng1314.user.service.IUserWalletInfoService;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.houbb.heaven.util.lang.StringUtil;
import lombok.SneakyThrows;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CloudManagerUserServiceImpl extends ServiceImpl<CloudManagerUserMapper, CloudManagerUser> implements ICloudManagerUserService {


    @Autowired
    private RemoteCloudManagerDeviceApi remoteCloudManagerDeviceApi;

    @Autowired
    private IUserWalletInfoService userWalletInfoService;

    @SneakyThrows
    @Override
    public ResponseWrap<CloudManagerUser> login(CloudManagerUserDTO dto) {
        CloudManagerUser cloudManagerUser = new CloudManagerUser();
        switch (dto.getRegisterTypeEnum()) {
            case CODE:
                cloudManagerUser = loginByCode(dto);
                break;
            case PASSWORD:
                cloudManagerUser = loginByPassword(dto);
                break;
            case WE_CHAT:
                cloudManagerUser = loginByWeChat(dto);
                break;
        }
        UserWalletInfo userWalletInfo = userWalletInfoService.getOne(Wrappers.<UserWalletInfo>lambdaQuery().eq(UserWalletInfo::getUserId, cloudManagerUser.getId()));
        if (userWalletInfo == null) {
            userWalletInfoService.openWallet(UserWalletOpenDTO.builder().userId(cloudManagerUser.getId()).build());
        }
        return ResponseWrap.<CloudManagerUser>instance().ok(cloudManagerUser);
    }

    @Override
    public CloudManagerUser getByUserAccount(CloudManagerUserDTO dto) {
        CloudManagerUser user = this.getOne(Wrappers.<CloudManagerUser>lambdaQuery().eq(CloudManagerUser::getUserAccount, dto.getUserAccount()));
        if (null == user) {
            throw new ValidFailedException("账号或密码错误");
        }
        return user;
    }

    @SneakyThrows
    @Override
    public boolean modifyPasswordByCode(CloudManagerUserModifyPasswordDTO dto) {
        if (StringUtils.isBlank(dto.getPassword())) {
            throw new ValidFailedException("密码不能为空");
        }
        CloudManagerUser one = this.getOne(Wrappers.<CloudManagerUser>lambdaQuery().eq(CloudManagerUser::getUserAccount, dto.getUserAccount()));
        if (null == one) {
            throw new ValidFailedException("用户信息有误");
        }
        return this.update(Wrappers.<CloudManagerUser>lambdaUpdate()
                .eq(CloudManagerUser::getUserAccount, dto.getUserAccount())
                .set(CloudManagerUser::getPassword, YunJiPasswordEncoder.encode(dto.getPassword())));
    }

    @Transactional
    @Override
    public void modifyUserAccount(CloudManagerUserModifyMobileDTO dto) throws ValidFailedException {
        CloudManagerUser cloudManagerUser = this.getOne(Wrappers.<CloudManagerUser>lambdaQuery().eq(CloudManagerUser::getUserAccount, dto.getOldMobile()));

        CloudManagerUser newUser = this.getOne(Wrappers.<CloudManagerUser>lambdaQuery().eq(CloudManagerUser::getUserAccount, dto.getNewMobile()));
        if (null == cloudManagerUser) {
            throw new ValidFailedException("账号不存在");
        }
        if (null != newUser) {
            throw new ValidFailedException("新手机号已经注册");
        }

        this.update(Wrappers.<CloudManagerUser>lambdaUpdate()
                .eq(CloudManagerUser::getId, cloudManagerUser.getId())
                .set(CloudManagerUser::getUserAccount, dto.getNewMobile())
                .set(CloudManagerUser::getCountryCode, dto.getCountryCode()));

        CloudManagerDeviceMatchUpdateDTO cloudManagerDeviceMatchUpdateDTO = new CloudManagerDeviceMatchUpdateDTO();
        cloudManagerDeviceMatchUpdateDTO.setNewUserAccount(dto.getNewMobile());
        cloudManagerDeviceMatchUpdateDTO.setOldUserAccount(dto.getOldMobile());
        remoteCloudManagerDeviceApi.updateByUserAccount(cloudManagerDeviceMatchUpdateDTO);
    }

    @Override
    public PageVo<CloudManagerUser> getPage(CloudManagerUserPageDTO dto) {
        //构建分页查询
        Long endPageSize = dto.getPageNum() * dto.getPageSize().longValue();
        Long startPageSize = (dto.getPageNum() - 1) * dto.getPageSize().longValue();

        //查询列表
        List<CloudManagerUser> list = baseMapper.queryList(dto, endPageSize, startPageSize);
        //获取渠道名 返回VO
        //封装为Page返回对象
        PageVo<CloudManagerUser> pageVo = new PageVo<>();
        pageVo.setData(list);
        pageVo.setPageNum(Long.valueOf(dto.getPageNum()));
        pageVo.setPageSize(Long.valueOf(dto.getPageSize()));
        //总数
        pageVo.setTotal(baseMapper.queryListCount(dto));
        return pageVo;
    }

    @Override
    public void resetPassword(CloudManagerUserModifyPasswordDTO dto) {
        //重置密码为手机号后六位
        dto.setPassword(dto.getUserAccount().substring(dto.getUserAccount().length() - 6));
        //重置密码方法
        modifyPasswordByCode(dto);
    }

    private CloudManagerUser loginByCode(CloudManagerUserDTO dto) {
        CloudManagerUser cloudManagerUser = this.getOne(Wrappers.<CloudManagerUser>lambdaQuery().eq(CloudManagerUser::getUserAccount, dto.getUserAccount()));
        if (null != cloudManagerUser) {

            //如果有账号有openId 并且 登陆有openId，提示微信已绑定
            if (StringUtil.isNotBlank(cloudManagerUser.getOpenId()) && StringUtil.isNotBlank(dto.getOpenid())) {
                throw new BusinessException("该微信已绑定账号");
            }

            if (StringUtil.isBlank(cloudManagerUser.getOpenId()) && StringUtil.isNotBlank(dto.getOpenid())) {
                this.update(Wrappers.<CloudManagerUser>lambdaUpdate()
                        .set(CloudManagerUser::getOpenId, dto.getOpenid())
                        .set(CloudManagerUser::getHeadImgUrl, dto.getHeadImgUrl())
                        .set(CloudManagerUser::getSex, dto.getSex())
                        .set(CloudManagerUser::getWechatName, dto.getNickname())
                        .eq(CloudManagerUser::getId, cloudManagerUser.getId()));
                return cloudManagerUser;
            }

            return cloudManagerUser;
        }
        String username = dto.getNickname();
        if (StringUtils.isBlank(username)) {
            username = UserConstants.DEFAULT_NAME_PREFIX.concat(dto.getUserAccount().substring(0, 3) + "****" + dto.getUserAccount().substring(dto.getUserAccount().length() - 4));
        }
        cloudManagerUser = CloudManagerUser.builder()
                .id(SnowFlake.nextId() + "")
                .userAccount(dto.getUserAccount())
                .countryCode(dto.getCountryCode())
                .username(dto.getNickname())
                .headImgUrl(dto.getHeadImgUrl())
                .username(username)
                .refreshToken(dto.getRefreshToken())
                .openId(dto.getOpenid())
                .wechatName(dto.getNickname())
                .build();
        this.save(cloudManagerUser);
        return cloudManagerUser;
    }

    private CloudManagerUser loginByPassword(CloudManagerUserDTO dto) throws ValidFailedException {
        CloudManagerUser cloudManagerUser = getByUserAccount(dto);
        if (null == cloudManagerUser) {
            throw new ValidFailedException("账号或密码错误");
        }
        if (StringUtils.isBlank(cloudManagerUser.getPassword())) {
            throw new ValidFailedException("请初始化秘密");
        }
        boolean matches = YunJiPasswordEncoder.matches(dto.getPassword(), cloudManagerUser.getPassword());
        if (matches) {
            return cloudManagerUser;
        }
        throw new ValidFailedException("账号或密码错误");
    }

    private CloudManagerUser loginByWeChat(CloudManagerUserDTO dto) {
        CloudManagerUser user = this.getOne(Wrappers.<CloudManagerUser>lambdaQuery().eq(CloudManagerUser::getOpenId, dto.getOpenid()));
        if (null != user) {
            return user;
        }
        return loginByCode(dto);
    }

}
