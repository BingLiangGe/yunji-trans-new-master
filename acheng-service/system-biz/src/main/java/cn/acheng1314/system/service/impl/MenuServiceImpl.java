package cn.acheng1314.system.service.impl;

import acheng1314.cn.exceptions.ValidFailedException;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.system.dto.*;
import cn.acheng1314.system.entity.SysMenu;
import cn.acheng1314.system.entity.SysRoleMenu;
import cn.acheng1314.system.enums.MenuType;
import cn.acheng1314.system.mapper.MenuMapper;
import cn.acheng1314.system.service.IMenuService;
import cn.acheng1314.system.service.IRoleMenuService;
import cn.acheng1314.system.vo.*;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.google.common.collect.Lists;
import lombok.SneakyThrows;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.interceptor.TransactionAspectSupport;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class MenuServiceImpl extends ServiceImpl<MenuMapper, SysMenu> implements IMenuService {

    @Autowired
    private MenuMapper menuMapper;

    @Autowired
    private IRoleMenuService roleMenuService;

    @SneakyThrows
    @Override
    public Boolean addMenu(AddMenuDTO dto) {
        SysMenu menu = JSONObject.parseObject(JSONObject.toJSONString(dto), SysMenu.class);
        //设置类型为菜单
        menu.setType(MenuType.MENU.getCode());
        boolean save = save(menu);
        if (save) {
            return true;
        }
        throw new ValidFailedException("添加菜单失败！请检查！");
    }

    @SneakyThrows
    @Override
    public Boolean addButton(AddButtonDTO dto) {
        SysMenu parentMenu = getById(dto.getParentId());
        if (null == parentMenu) {
            throw new ValidFailedException("未找到上级菜单，请检查！");
        }
        SysMenu menu = JSONObject.parseObject(JSONObject.toJSONString(dto), SysMenu.class);
        menu.setType(MenuType.BUTTON.getCode());
        boolean save = save(menu);
        if (save) {
            return true;
        }
        throw new ValidFailedException("添加按钮失败！请检查！");
    }


    @SneakyThrows
    @Override
    public MenuVo getMenu(Long adminId) {
        //先获取角色，再根据角色中的权限id获取菜单跟权限
//        List<SysMenu> allMenu = list();

        //获取权限内的菜单
        List<SysMenu> allMenu = menuMapper.getMenu(adminId);
        MenuVo menuVo = obtainMenuVo(allMenu);
        return menuVo;
    }

    private MenuVo obtainMenuVo(List<SysMenu> allMenu) throws Exception {
        //将递归遍历转换为遍历
        //获取所有的菜单，不包含根菜单
        Map<Integer, List<SysMenu>> menus = allMenu.stream()
                .filter(sysMenu -> sysMenu.getType().equals(MenuType.MENU.getCode()))
                .collect(Collectors.toMap(SysMenu::getParentId
                        , Lists::newArrayList
                        , (List<SysMenu> newValueList, List<SysMenu> oldValueList) -> {
                            oldValueList.addAll(newValueList);
                            return oldValueList;
                        }
                ));

        //获取所有按钮
        Map<Integer, List<SysMenu>> buttons = allMenu.stream()
                .filter(sysMenu -> sysMenu.getType().equals(MenuType.BUTTON.getCode()))
                .collect(Collectors.toMap(SysMenu::getParentId
                        , Lists::newArrayList
                        , (List<SysMenu> newValueList, List<SysMenu> oldValueList) -> {
                            oldValueList.addAll(newValueList);
                            return oldValueList;
                        }
                ));

        //这里添加权限过滤，关闭掉我们不需要的菜单和按钮
        List<SysMenu> root = allMenu.stream().filter(menu -> menu.getParentId().equals(0)).collect(Collectors.toList());

        if (CollectionUtils.isEmpty(root)) {
            throw new Exception("暂无菜单!");
        }

        if (root.size() > 1) {
            throw new Exception("存在多个根菜单!");
        }

        MenuVo menuVo = JSONObject.parseObject(JSONObject.toJSONString(root.get(0)), MenuVo.class);
        menuVo.setMenus(collectMenu(menus, buttons, menuVo.getId()));
        return menuVo;
    }

    private List<MenuVo> collectMenu(Map<Integer, List<SysMenu>> menus, Map<Integer, List<SysMenu>> buttons, Integer rootIndex) {
        List<MenuVo> result = new ArrayList<>();
        List<SysMenu> menuList = menus.get(rootIndex);
        if (CollectionUtils.isEmpty(menuList)) {
            return null;
        }

        for (SysMenu sysMenu : menuList) {
            MenuVo menuVo = JSONObject.parseObject(JSONObject.toJSONString(sysMenu), MenuVo.class);
            List<MenuVo> menuVos = collectMenu(menus, buttons, menuVo.getId());
            if (CollectionUtils.isNotEmpty(menuVos)) {
                menuVo.setMenus(menuVos);
            }
            List<SysMenu> buttonTmp = buttons.get(menuVo.getId());
            if (CollectionUtils.isNotEmpty(buttonTmp)) {
                List<ButtonVO> buttonVos = buttonTmp.stream().map(
                        menu -> JSONObject.parseObject(JSONObject.toJSONString(menu), ButtonVO.class)
                ).collect(Collectors.toList());
                menuVo.setButtons(buttonVos);
            }
            result.add(menuVo);
        }
        return result;
    }

    @SneakyThrows
    @Override
    public Boolean updateMenu(UpdateMenuDTO dto) {
        if (1 == dto.getId()) {
            throw new ValidFailedException("禁止修改根菜单！");
        }
        SysMenu menu = JSONObject.parseObject(JSONObject.toJSONString(dto), SysMenu.class);
        //设置类型为菜单
        menu.setType(MenuType.MENU.getCode());
        if (this.updateById(menu)) {
            return Boolean.TRUE;
        } else {
            throw new ValidFailedException("修改菜单失败！");
        }
    }

    @SneakyThrows
    @Override
    public Boolean updateButton(UpdateButtonDTO dto) {
        if (1 == dto.getId()) {
            throw new ValidFailedException("禁止修改根菜单！");
        }
        SysMenu menu = JSONObject.parseObject(JSONObject.toJSONString(dto), SysMenu.class);
        //设置类型为菜单
        menu.setType(MenuType.BUTTON.getCode());
        if (this.updateById(menu)) {
            return Boolean.TRUE;
        } else {
            throw new ValidFailedException("修改按钮失败！");
        }
    }

    @SneakyThrows
    @Override
    public Boolean delMenuOrButton(DelMenuOrButtonDTO dto) {
        if (1 == dto.getId()) {
            throw new ValidFailedException("禁止修改根菜单！");
        }

        List<SysMenu> menuList = list(Wrappers.<SysMenu>lambdaQuery().eq(SysMenu::getParentId, dto.getId()));
        if (CollectionUtils.isNotEmpty(menuList)) {
            throw new ValidFailedException("该菜单有下级菜单，删除失败！");
        }
        if (this.removeById(dto.getId())) {
            return Boolean.TRUE;
        } else {
            throw new ValidFailedException("修改按钮失败！");
        }
    }

    @Override
    @Transactional
    public ResponseWrap<Boolean> updateRoleMenu(UpdateRoleMenuDTO dto) {
        try {
            roleMenuService.remove(Wrappers.<SysRoleMenu>lambdaUpdate()
                    .eq(SysRoleMenu::getRoleId, dto.getRoleId()));

            List<SysRoleMenu> menus = dto.getMenuIds().stream()
                    .map(menuId -> {
                        SysRoleMenu sysRoleMenu = new SysRoleMenu();
                        sysRoleMenu.setRoleId(dto.getRoleId());
                        sysRoleMenu.setMenuId(menuId);
                        return sysRoleMenu;
                    }).collect(Collectors.toList());

            boolean noRoot = menus.stream().noneMatch(sysRoleMenu -> sysRoleMenu.getMenuId().equals(1));
            if (noRoot) {
                SysRoleMenu root = new SysRoleMenu(dto.getRoleId(), 1);
                menus.add(root);
            }
            roleMenuService.saveBatch(menus);
        } catch (Exception e) {
            log.error("系统服务 -> 修改角色权限失败!", e);
            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
            return ResponseWrap.<Boolean>instance().initHttpCode(HttpStatus.BAD_REQUEST, "修改角色权限失败!");
        }
        return ResponseWrap.<Boolean>instance().wrap(Boolean.TRUE, "修改角色权限成功!");
    }

    @SneakyThrows
    @Override
    public ResponseWrap<MenuTreeVO> menuTree(RoleIdDTO dto) {
        //全部
        List<SysMenu> allMenu = list();
        //获取
        List<SysMenu> myMenu = menuMapper.listMenusByRoleId(dto.getRoleId());

        //将递归遍历转换为遍历
        //获取所有的菜单，不包含根菜单
        Map<Integer, List<SysMenu>> menus = allMenu.stream()
                .filter(sysMenu -> sysMenu.getType().equals(MenuType.MENU.getCode()))
                .collect(Collectors.toMap(SysMenu::getParentId
                        , Lists::newArrayList
                        , (List<SysMenu> newValueList, List<SysMenu> oldValueList) -> {
                            oldValueList.addAll(newValueList);
                            return oldValueList;
                        }
                ));

        //获取所有按钮
        Map<Integer, List<SysMenu>> buttons = allMenu.stream()
                .filter(sysMenu -> sysMenu.getType().equals(MenuType.BUTTON.getCode()))
                .collect(Collectors.toMap(SysMenu::getParentId
                        , Lists::newArrayList
                        , (List<SysMenu> newValueList, List<SysMenu> oldValueList) -> {
                            oldValueList.addAll(newValueList);
                            return oldValueList;
                        }
                ));

        List<Integer> myMenuIds = myMenu.stream().map(sysMenu -> sysMenu.getId()).collect(Collectors.toList());

        List<SysMenu> root = allMenu.stream().filter(menu -> menu.getParentId().equals(0)).collect(Collectors.toList());

        if (CollectionUtils.isEmpty(root)) {
            throw new Exception("暂无菜单!");
        }

        if (root.size() > 1) {
            throw new Exception("存在多个根菜单!");
        }

        MenuTreeVO menuTreeVO = JSONObject.parseObject(JSONObject.toJSONString(root.get(0)), MenuTreeVO.class);
        menuTreeVO.setChecked(Boolean.TRUE);
        menuTreeVO.setMenus(checkedMenu(menus, buttons, menuTreeVO.getId(), myMenuIds));

        return ResponseWrap.<MenuTreeVO>instance().wrap(menuTreeVO, "获取菜单树成功!");
    }

    private List<MenuTreeVO> checkedMenu(Map<Integer, List<SysMenu>> menus, Map<Integer, List<SysMenu>> buttons, Integer rootIndex, List<Integer> myMenuIds) {
        List<MenuTreeVO> result = new ArrayList<>();
        List<SysMenu> menuList = menus.get(rootIndex);
        if (CollectionUtils.isEmpty(menuList)) {
            return null;
        }

        for (SysMenu sysMenu : menuList) {
            MenuTreeVO menuTreeVO = JSONObject.parseObject(JSONObject.toJSONString(sysMenu), MenuTreeVO.class);
            List<MenuTreeVO> menuTreeVOS = checkedMenu(menus, buttons, menuTreeVO.getId(), myMenuIds);
            if (myMenuIds.contains(menuTreeVO.getId())) {
                menuTreeVO.setChecked(true);
            }
            if (CollectionUtils.isNotEmpty(menuTreeVOS)) {
                menuTreeVO.setMenus(menuTreeVOS);
            }

            List<SysMenu> buttonTmp = buttons.get(menuTreeVO.getId());
            if (CollectionUtils.isNotEmpty(buttonTmp)) {
                List<ButtonTreeVO> buttonTreeVOS = buttonTmp.stream().map(
                        menu -> {
                            ButtonTreeVO buttonTreeVO = JSONObject.parseObject(JSONObject.toJSONString(menu), ButtonTreeVO.class);
                            if (myMenuIds.contains(buttonTreeVO.getId())) {
                                buttonTreeVO.setChecked(true);
                            }
                            return buttonTreeVO;
                        }
                ).collect(Collectors.toList());
                menuTreeVO.setButtons(buttonTreeVOS);
            }
            result.add(menuTreeVO);
        }
        return result;
    }

    @Override
    public ResponseWrap<List<UserMenuVO>> listMenus(MenuListDTO dto) {
        List<UserMenuVO> userMenus = menuMapper.listMenus(dto.getUserIds());
        return ResponseWrap.<List<UserMenuVO>>instance().wrap(userMenus, "获取权限列表成功!");
    }

    @SneakyThrows
    @Override
    public ResponseWrap<MenuVo> allMenu() {
        List<SysMenu> allMenu = list();
        MenuVo menuVo = obtainMenuVo(allMenu);
        return ResponseWrap.<MenuVo>instance().wrap(menuVo, "获取全部菜单成功!");
    }

}
