package cn.acheng1314.im.service;

import cn.acheng1314.im.dto.UserInfoDTO;
import cn.acheng1314.im.entity.UserInfo;
import com.baomidou.mybatisplus.extension.service.IService;

public interface IUserInfoService extends IService<UserInfo> {

    /**
     * 根据用户账号查询用户信息
     *
     * @param account
     * @return
     */
    UserInfo getInfoByAccount(String account);

    /**
     * 保存im用户信息
     *
     * @param dto
     */
    void register(UserInfoDTO dto);
}
