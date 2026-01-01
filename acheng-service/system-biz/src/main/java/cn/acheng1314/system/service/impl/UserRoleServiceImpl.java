package cn.acheng1314.system.service.impl;

import cn.acheng1314.system.entity.SysUserRole;
import cn.acheng1314.system.mapper.UserRoleMapper;
import cn.acheng1314.system.service.IRoleMenuService;
import cn.acheng1314.system.service.IUserRoleService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

@Service
public class UserRoleServiceImpl extends ServiceImpl<UserRoleMapper, SysUserRole> implements IUserRoleService {
}
