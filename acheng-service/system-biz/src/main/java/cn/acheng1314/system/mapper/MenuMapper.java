package cn.acheng1314.system.mapper;

import cn.acheng1314.system.entity.SysMenu;
import cn.acheng1314.system.vo.UserMenuVO;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 菜单操作
 *
 * @author cheng
 */
@Repository
public interface MenuMapper extends BaseMapper<SysMenu> {
    List<SysMenu> getMenu(Long adminId);

    List<UserMenuVO> listMenus(@Param("userIds") List<Long> userIds);

    List<SysMenu> listMenusByRoleId(Integer roleId);
}
