package cn.acheng1314.system.feign;

import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.system.dto.*;
import cn.acheng1314.system.entity.SysRole;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(contextId = "sysRoleService", value = "acheng-system")
public interface RemoteSysRoleApi {

    /**
     * 添加角色
     *
     * @param dto
     * @return
     */
    @PostMapping("/sys/role/addRole")
    ResponseWrap<Boolean> addRole(@RequestBody AddRoleDTO dto);

    /**
     * 修改角色
     *
     * @param dto
     * @return
     */
    @PostMapping("/sys/role/updateRole")
    ResponseWrap<Boolean> updateRole(@RequestBody UpdateRoleDTO dto);

    /**
     * 角色列表
     *
     * @param dto
     * @return
     */
    @PostMapping("/sys/role/page")
    ResponseWrap<PageVo<SysRole>> page(@RequestBody RolePageDTO dto);

    /**
     * 角色删除
     *
     * @param dto
     * @return
     */
    @PostMapping("/sys/role/del")
    ResponseWrap<Boolean> del(@RequestBody DelRoleDTO dto);

    /**
     * 管理员角色列表
     *
     * @param dto
     * @return
     */
    @PostMapping("/sys/role/rolePage")
    ResponseWrap<PageVo<SysRole>> rolePage(@RequestBody UserRolePageDTO dto);

    /**
     * 修改管理员角色
     *
     * @param dto
     * @return
     */
    @PostMapping("/sys/role/updateUserRole")
    ResponseWrap<Boolean> updateUserRole(@RequestBody UpdateUserRoleDTO dto);
}
