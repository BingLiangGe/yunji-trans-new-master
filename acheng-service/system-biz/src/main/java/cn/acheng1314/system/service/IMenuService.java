package cn.acheng1314.system.service;

import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.system.dto.*;
import cn.acheng1314.system.entity.SysMenu;
import cn.acheng1314.system.vo.MenuTreeVO;
import cn.acheng1314.system.vo.MenuVo;
import cn.acheng1314.system.vo.UserMenuVO;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

public interface IMenuService extends IService<SysMenu> {

    /**
     * 添加菜单
     *
     * @param dto
     * @return
     */
    Boolean addMenu(AddMenuDTO dto);

    /**
     * 添加页面按钮
     *
     * @param dto
     * @return
     */
    Boolean addButton(AddButtonDTO dto);

    MenuVo getMenu(Long adminId);

    Boolean updateMenu(UpdateMenuDTO dto);

    Boolean updateButton(UpdateButtonDTO dto);

    Boolean delMenuOrButton(DelMenuOrButtonDTO dto);

    ResponseWrap<Boolean> updateRoleMenu(UpdateRoleMenuDTO dto);

    ResponseWrap<MenuTreeVO> menuTree(RoleIdDTO dto);

    ResponseWrap<List<UserMenuVO>> listMenus(MenuListDTO dto);

    ResponseWrap<MenuVo> allMenu();
}
