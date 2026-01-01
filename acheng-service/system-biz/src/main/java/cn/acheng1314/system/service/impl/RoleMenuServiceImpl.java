package cn.acheng1314.system.service.impl;

import cn.acheng1314.system.entity.SysRoleMenu;
import cn.acheng1314.system.mapper.RoleMenuMapper;
import cn.acheng1314.system.service.IRoleMenuService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

@Service
public class RoleMenuServiceImpl extends ServiceImpl<RoleMenuMapper, SysRoleMenu> implements IRoleMenuService {
}
