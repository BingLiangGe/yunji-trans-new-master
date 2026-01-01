package cn.acheng1314.system.service;

import acheng1314.cn.exceptions.NotFoundException;
import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.system.dto.*;
import cn.acheng1314.system.entity.SysAdminUser;
import cn.acheng1314.system.vo.AdminUserInfoVO;
import cn.acheng1314.system.vo.AdminUserVO;
import com.baomidou.mybatisplus.extension.service.IService;

public interface IAdminUserService extends IService<SysAdminUser> {

    Boolean addOneUser(AdminUserDTO dto) throws Exception;

    /**
     * 更新管理员用户，登陆名称不能变更
     */
    Boolean updateOneUser(UpdateAdminUserDTO dto) throws Exception;

    AdminUserInfoVO getAdminUserInfo(String username) throws NotFoundException;

    ResponseWrap<PageVo<AdminUserVO>> userPage(AdminUserPageDTO dto);
}
