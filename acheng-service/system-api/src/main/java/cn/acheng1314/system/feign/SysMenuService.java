package cn.acheng1314.system.feign;

import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.system.dto.*;
import cn.acheng1314.system.vo.MenuTreeVO;
import cn.acheng1314.system.vo.MenuVo;
import cn.acheng1314.system.vo.UserMenuVO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@FeignClient(contextId = "sysMenuService", value = "acheng-system")
public interface SysMenuService {

    /**
     * 获取管理员菜单
     *
     * @param dto
     * @return
     */
    @PostMapping("/menu/getMenuByAdmin")
    ResponseWrap<MenuVo> getMenuByAdmin(@RequestBody AdminIdDTO dto);

    /**
     * 添加菜单
     *
     * @param dto
     * @return
     */
    @PostMapping("/menu/addMenu")
    ResponseWrap<Boolean> addMenu(@RequestBody AddMenuDTO dto);

    /**
     * 添加页面按钮
     *
     * @param dto
     * @return
     */
    @PostMapping("/menu/addButton")
    ResponseWrap<Boolean> addButton(@RequestBody AddButtonDTO dto);

    @PostMapping("/menu/updateMenu")
    ResponseWrap<Boolean> updateMenu(@RequestBody UpdateMenuDTO dto);

    @PostMapping("/menu/updateButton")
    ResponseWrap<Boolean> updateButton(@RequestBody UpdateButtonDTO dto);

    @PostMapping("/menu/delMenuOrButton")
    ResponseWrap<Boolean> delMenuOrButton(@RequestBody DelMenuOrButtonDTO dto);

    /**
     * 角色权限树
     * @param dto
     * @return
     */
    @PostMapping("/menu/menuTree")
    ResponseWrap<MenuTreeVO> menuTree(@RequestBody RoleIdDTO dto);

    /**
     * 修改角色权限
     * @param dto
     * @return
     */
    @PostMapping("/menu/updateRoleMenu")
    ResponseWrap<Boolean> updateRoleMenu(@RequestBody UpdateRoleMenuDTO dto);

    /**
     * 获取用户权限列表
     * @param dto
     * @return
     */
    @PostMapping("/menu/listMenus")
    ResponseWrap<List<UserMenuVO>> listMenus(@RequestBody MenuListDTO dto);

    /**
     * 全部菜单
     * @return
     */
    @PostMapping("/menu/allMenu")
    ResponseWrap<MenuVo> allMenu();


}
