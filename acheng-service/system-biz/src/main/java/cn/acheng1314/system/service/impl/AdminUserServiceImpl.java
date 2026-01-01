package cn.acheng1314.system.service.impl;

import acheng1314.cn.exceptions.NotFoundException;
import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import acheng1314.cn.util.EncryptUtils;
import cn.acheng1314.system.config.SystemConfig;
import cn.acheng1314.system.dto.AdminUserDTO;
import cn.acheng1314.system.dto.AdminUserPageDTO;
import cn.acheng1314.system.dto.UpdateAdminUserDTO;
import cn.acheng1314.system.entity.SysAdminUser;
import cn.acheng1314.system.mapper.AdminUserMapper;
import cn.acheng1314.system.service.IAdminUserService;
import cn.acheng1314.system.vo.AdminUserInfoVO;
import cn.acheng1314.system.vo.AdminUserVO;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Slf4j
public class AdminUserServiceImpl extends ServiceImpl<AdminUserMapper, SysAdminUser> implements IAdminUserService {

    @Autowired
    private SystemConfig systemConfig;

    @Override
    public Boolean addOneUser(AdminUserDTO dto) throws Exception {
        if (StringUtils.isAnyBlank(dto.getUsername(), dto.getPassword())) {
            throw new Exception("用户名或密码不能为空！");
        }

        SysAdminUser sysAdminUser = JSONObject.parseObject(JSONObject.toJSONString(dto), SysAdminUser.class);
        LocalDateTime now = LocalDateTime.now();
        sysAdminUser.setCreateTime(now);

        sysAdminUser.setPassword(EncryptUtils.encryptPassword(dto.getPassword().toLowerCase(), systemConfig.getSalt()));
        sysAdminUser.setEnabled(Boolean.TRUE);
        return this.save(sysAdminUser);
    }

    @Override
    public Boolean updateOneUser(UpdateAdminUserDTO dto) throws Exception {
        return this.update(Wrappers.<SysAdminUser>lambdaUpdate()
                .eq(SysAdminUser::getId, dto.getId())
                .set(StringUtils.isNotBlank(dto.getNickname()), SysAdminUser::getNickname, dto.getNickname())
                .set(StringUtils.isNotBlank(dto.getUsername()), SysAdminUser::getUsername, dto.getUsername())
                .set(null != dto.getSex(), SysAdminUser::getSex, dto.getSex())
                .set(StringUtils.isNotBlank(dto.getMobile()), SysAdminUser::getMobile, dto.getMobile())
                .set(StringUtils.isNotBlank(dto.getDepartment()), SysAdminUser::getDepartment, dto.getDepartment())
                .set(StringUtils.isNotBlank(dto.getJobTitle()), SysAdminUser::getJobTitle, dto.getJobTitle())
                .set(StringUtils.isNotBlank(dto.getEmail()), SysAdminUser::getEmail, dto.getEmail())
                .set(null != dto.getEnabled(), SysAdminUser::getEnabled, dto.getEnabled())
                .set(StringUtils.isNotBlank(dto.getPassword()), SysAdminUser::getPassword, EncryptUtils.encryptPassword(dto.getPassword().toLowerCase(), systemConfig.getSalt())));
    }

    @Override
    public AdminUserInfoVO getAdminUserInfo(String username) throws NotFoundException {
        AdminUserInfoVO adminUserVO = new AdminUserInfoVO();

        SysAdminUser sysAdminUser = getOne(Wrappers.<SysAdminUser>lambdaQuery().eq(SysAdminUser::getUsername, username));
        if (null == sysAdminUser) {
            throw new NotFoundException("用户" + username + "未找到！");
        }

        adminUserVO.setSysAdminUser(sysAdminUser);
        return adminUserVO;
    }

    @Override
    public ResponseWrap<PageVo<AdminUserVO>> userPage(AdminUserPageDTO dto) {
        IPage<SysAdminUser> userPage = page(new Page<>(dto.getPageNum(), dto.getPageSize())
                , Wrappers.<SysAdminUser>lambdaQuery()
                        .eq(StringUtils.isNotBlank(dto.getUsername()), SysAdminUser::getUsername, dto.getUsername())
                        .eq(StringUtils.isNotBlank(dto.getNickname()), SysAdminUser::getNickname, dto.getNickname())
                        .ge(null != dto.getCreateTimeStart() && null == dto.getCreateTimeEnd(), SysAdminUser::getCreateTime, dto.getCreateTimeStart())
                        .le(null == dto.getCreateTimeStart() && null != dto.getCreateTimeEnd(), SysAdminUser::getCreateTime, dto.getCreateTimeEnd())
                        .ge(null != dto.getCreateTimeStart() && null != dto.getCreateTimeEnd(), SysAdminUser::getCreateTime, dto.getCreateTimeStart())
                        .le(null != dto.getCreateTimeStart() && null != dto.getCreateTimeEnd(), SysAdminUser::getCreateTime, dto.getCreateTimeEnd()));

        IPage<AdminUserVO> page = new Page<>(dto.getPageNum(), dto.getPageSize());
        List<SysAdminUser> records = userPage.getRecords();
        if (CollectionUtils.isEmpty(records)) {
            return ResponseWrap.<AdminUserVO>instance().coverToPage(page, "管理员分页获取成功!");
        }

        List<AdminUserVO> vos = records.stream()
                .map(sysAdminUser -> JSONObject.parseObject(JSONObject.toJSONString(sysAdminUser), AdminUserVO.class))
                .collect(Collectors.toList());

        page.setRecords(vos);
        page.setTotal(userPage.getTotal());
        return ResponseWrap.<AdminUserVO>instance().coverToPage(page, "管理员分页获取成功!");
    }

}
