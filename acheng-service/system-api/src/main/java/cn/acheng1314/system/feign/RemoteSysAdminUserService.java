package cn.acheng1314.system.feign;

import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.system.dto.AdminUserDTO;
import cn.acheng1314.system.dto.AdminUserPageDTO;
import cn.acheng1314.system.dto.AdminUserQueryOneDTO;
import cn.acheng1314.system.dto.UpdateAdminUserDTO;
import cn.acheng1314.system.entity.SysAdminUser;
import cn.acheng1314.system.vo.AdminUserInfoVO;
import cn.acheng1314.system.vo.AdminUserVO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

@FeignClient(contextId = "remoteSysAdminUserService", value = "acheng-system")
public interface RemoteSysAdminUserService {


    @PostMapping(value = "/sys/admin/{username}", produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @ResponseBody
    ResponseWrap<AdminUserInfoVO> getAdmin(@PathVariable("username") String username);

    @PostMapping(value = "/sys/admin/getAdminUserByUserName", produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    ResponseWrap<SysAdminUser> getAdminUserByUserName(@RequestBody AdminUserQueryOneDTO dto);

    @GetMapping(value = "/sys/admin/getAdminUserById/{userId}")
    ResponseWrap<SysAdminUser> getAdminUserById(@PathVariable("userId") Long userId);

    @PostMapping(value = "/sys/admin/addAdmin", produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    ResponseWrap<Boolean> addAdmin(@RequestBody AdminUserDTO dto);

    @PostMapping(value = "/sys/admin/update", produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    ResponseWrap<Boolean> update(@RequestBody UpdateAdminUserDTO dto);

    @PostMapping("/sys/admin/page")
    ResponseWrap<PageVo<AdminUserVO>> page(@RequestBody AdminUserPageDTO dto);

}
