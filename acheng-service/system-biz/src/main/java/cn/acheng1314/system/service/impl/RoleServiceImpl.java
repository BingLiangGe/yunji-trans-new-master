package cn.acheng1314.system.service.impl;

import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.system.dto.*;
import cn.acheng1314.system.entity.SysRole;
import cn.acheng1314.system.entity.SysUserRole;
import cn.acheng1314.system.mapper.RoleMapper;
import cn.acheng1314.system.mapper.UserRoleMapper;
import cn.acheng1314.system.service.IRoleService;
import cn.acheng1314.system.service.IUserRoleService;
import cn.acheng1314.system.vo.UserRoleVO;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.interceptor.TransactionAspectSupport;
import org.springframework.util.Assert;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@Slf4j
public class RoleServiceImpl extends ServiceImpl<RoleMapper, SysRole> implements IRoleService {

    @Autowired
    private RoleMapper roleMapper;

    @Autowired
    private IUserRoleService userRoleService;

    @Autowired
    private UserRoleMapper userRoleMapper;


    @Override
    public ResponseWrap<Boolean> addRole(AddRoleDTO dto) {
        SysRole sysRole = JSONObject.parseObject(JSONObject.toJSONString(dto), SysRole.class);
        sysRole.setCreateTime(LocalDateTime.now());

        Boolean result = Boolean.FALSE;

        try {
            result = this.save(sysRole);
            Assert.isTrue(result, "角色添加失败!");
        } catch (Exception e) {
            log.error("系统服务 -> 角色添加失败!{}", e);
            if (e instanceof DuplicateKeyException) {
                if (e.toString().contains("unq_role_name")) {
                    return ResponseWrap.<Boolean>instance().initHttpCode(HttpStatus.BAD_REQUEST, "角色名称重复!");
                }
            }
        }
        return ResponseWrap.<Boolean>instance().wrap(result, "角色添加成功!");
    }

    @Override
    public ResponseWrap<Boolean> updateRole(UpdateRoleDTO dto) {
        Boolean result = Boolean.FALSE;
        try {
            result = this.update(Wrappers.<SysRole>lambdaUpdate()
                    .set(SysRole::getRoleName, dto.getRoleName())
                    .set(SysRole::getDescription, dto.getDescription())
                    .set(SysRole::getUpdateTime, LocalDateTime.now())
                    .eq(SysRole::getId, dto.getId()));
            Assert.isTrue(result, "角色修改失败!");
        } catch (Exception e) {
            log.error("系统服务 -> 修改角色失败!", e);
            if (e instanceof DuplicateKeyException) {
                if (e.toString().contains("unq_role_name")) {
                    return ResponseWrap.<Boolean>instance().initHttpCode(HttpStatus.BAD_REQUEST, "角色名称重复!");
                }
            }
            return ResponseWrap.<Boolean>instance().initHttpCode(HttpStatus.BAD_REQUEST, "角色修改失败!");
        }
        return ResponseWrap.<Boolean>instance().wrap(result, "角色修改成功!");
    }

    @Override
    public ResponseWrap<PageVo<SysRole>> rolePage(RolePageDTO dto) {
        IPage<SysRole> page = page(new Page<>(dto.getPageNum(), dto.getPageSize())
                , Wrappers.<SysRole>lambdaQuery()
                        .eq(StringUtils.isNotBlank(dto.getRoleName()), SysRole::getRoleName, dto.getRoleName())
                        .orderByDesc(SysRole::getCreateTime));
        return ResponseWrap.<SysRole>instance().coverToPage(page, "角色分页获取成功!");
    }

    @Override
    public ResponseWrap<Boolean> delRole(DelRoleDTO dto) {
        List<Integer> ids = dto.getIds();
        log.info("删除角色ID -> {}", ids);

        Boolean result = Boolean.FALSE;

        try {
            if (ids.size() > 1) {
                result = this.removeByIds(ids);
            } else {
                result = this.removeById(ids.get(0));
            }
        } catch (Exception e) {
            log.error("系统服务 -> 角色删除失败!{}", e);
            return ResponseWrap.<Boolean>instance().initHttpCode(HttpStatus.BAD_REQUEST, "角色删除失败!");
        }
        return ResponseWrap.<Boolean>instance().wrap(result, "角色删除成功!");
    }

    @Override
    public ResponseWrap<PageVo<UserRoleVO>> userRolePage(UserRolePageDTO dto) {
        IPage<SysRole> rolePage = roleMapper.selectPage(new Page<>(dto.getPageNum(), dto.getPageSize()), Wrappers.lambdaQuery());

        IPage<UserRoleVO> page = new Page<>(dto.getPageNum(), dto.getPageSize());
        List<SysRole> records = rolePage.getRecords();
        if (CollectionUtils.isEmpty(records)) {
            return ResponseWrap.<UserRoleVO>instance().coverToPage(page, "获取用户角色列表成功!");
        }

        List<Integer> ids = records
                .stream()
                .map(SysRole::getId)
                .collect(Collectors.toList());

        //这一页角色当中,被操作的管理员(adminId)拥有的部分
        List<Integer> roleIds = roleMapper.screenRoleIds(dto.getAdminId(), ids);

        List<UserRoleVO> vos = records
                .stream().map(sysRole -> convertVo(sysRole, roleIds)).collect(Collectors.toList());

        page.setRecords(vos);
        page.setTotal(rolePage.getTotal());
        return ResponseWrap.<UserRoleVO>instance().coverToPage(page, "获取用户角色列表成功!");
    }

    private UserRoleVO convertVo(SysRole sysRole, List<Integer> roleIds) {
        UserRoleVO vo = JSONObject.parseObject(JSONObject.toJSONString(sysRole), UserRoleVO.class);
        if (roleIds.contains(vo.getId())) {
            vo.setChecked(true);
        }
        return vo;
    }


    @Override
    @Transactional
    public ResponseWrap<Boolean> updateUserRole(UpdateUserRoleDTO dto) {
        List<Integer> roleIds = dto.getRoleCheckedList()
                .stream()
                .map(RoleCheckedVO::getId)
                .collect(Collectors.toList());

        //获取用户实际拥有的权限
        List<Integer> oldRoleIds = roleMapper.screenRoleIds(dto.getUserId(), roleIds);

        Map<Boolean, List<RoleCheckedVO>> rolesMap = dto.getRoleCheckedList()
                .stream()
                .collect(Collectors.partitioningBy(RoleCheckedVO::getChecked));

        //已勾选
        List<RoleCheckedVO> checked = rolesMap.get(Boolean.TRUE);
        //未勾选
        List<RoleCheckedVO> nonChecked = rolesMap.get(Boolean.FALSE);

        //已勾选,但实际不拥有该角色(需要添加)
        List<SysUserRole> needSave = checked.stream()
                .filter(vo -> !oldRoleIds.contains(vo.getId()))
                .map(vo -> {
                    SysUserRole sysUserRole = new SysUserRole();
                    sysUserRole.setRoleId(vo.getId());
                    sysUserRole.setUserId(dto.getUserId());
                    return sysUserRole;
                })
                .collect(Collectors.toList());

        //未勾选,但实际拥有该角色(需要移除)
        List<Integer> needRemove = nonChecked.stream()
                .filter(vo -> oldRoleIds.contains(vo.getId()))
                .map(RoleCheckedVO::getId)
                .collect(Collectors.toList());

        try {
            if (CollectionUtils.isNotEmpty(needSave)) {
                userRoleService.saveBatch(needSave);
            }
            if (CollectionUtils.isNotEmpty(needRemove)) {
                userRoleMapper.delete(Wrappers.<SysUserRole>lambdaUpdate()
                        .eq(SysUserRole::getUserId, dto.getUserId())
                        .in(SysUserRole::getRoleId, needRemove));
            }
        } catch (Exception e) {
            log.error("系统服务 -> 修改用户角色失败!", e);
            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
            return ResponseWrap.<Boolean>instance().initHttpCode(HttpStatus.BAD_REQUEST, "修改用户角色失败!");
        }
        return ResponseWrap.<Boolean>instance().wrap(Boolean.TRUE, "修改用户角色成功!");
    }
}
