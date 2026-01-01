package cn.acheng1314.system.mapper;

import cn.acheng1314.system.dto.UserRolePageDTO;
import cn.acheng1314.system.entity.SysRole;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RoleMapper extends BaseMapper<SysRole> {
    IPage<SysRole> selectRolePage(Page<Object> objectPage,@Param("dto") UserRolePageDTO dto);

    List<Integer> screenRoleIds(@Param("userId") Long adminId,@Param("ids") List<Integer> ids);
}
