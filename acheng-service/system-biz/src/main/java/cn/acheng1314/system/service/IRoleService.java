package cn.acheng1314.system.service;

import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.system.dto.*;
import cn.acheng1314.system.entity.SysRole;
import cn.acheng1314.system.vo.UserRoleVO;
import com.baomidou.mybatisplus.extension.service.IService;

public interface IRoleService extends IService<SysRole> {
    ResponseWrap<Boolean> addRole(AddRoleDTO dto);

    ResponseWrap<Boolean> updateRole(UpdateRoleDTO dto);

    ResponseWrap<PageVo<SysRole>> rolePage(RolePageDTO dto);

    ResponseWrap<Boolean> delRole(DelRoleDTO dto);

    ResponseWrap<PageVo<UserRoleVO>> userRolePage(UserRolePageDTO dto);

    ResponseWrap<Boolean> updateUserRole(UpdateUserRoleDTO dto);
}
