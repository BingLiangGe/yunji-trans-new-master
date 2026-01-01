package cn.acheng1314.system.mapper;

import cn.acheng1314.system.entity.SysAdminUser;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.*;
import org.apache.ibatis.session.RowBounds;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 管理员
 *
 * @author pangcheng
 */
@Repository
public interface AdminUserMapper extends BaseMapper<SysAdminUser> {


    @Select("SELECT * FROM `sys_admin_user`")
    List<SysAdminUser> findAll();

    @Select("SELECT * FROM `sys_admin_user` where `login_name` = #{key}")
    SysAdminUser findOneByKey(@Param("key") String key);

    @Update("UPDATE `sys_admin_user` SET `used` = 0 where `login_name` = #{key}")
    Boolean delUser(@Param("key") String key);

    @Insert("INSERT `sys_admin_user` " +
            "(`name`,`login_name`, `password`, `duty`, `create_date`, `used`)" +
            "    VALUES (#{name}, #{loginName}, #{password}, #{duty}, #{createDate}, #{used});")
    @SelectKey(statement = "SELECT LAST_INSERT_ID()", keyProperty = "id", before = false, resultType = Long.class)
    Boolean addUser(SysAdminUser sysAdminUser);

    List<SysAdminUser> selectPage(RowBounds rowBounds, Wrapper<SysAdminUser> wrapper);

    List<SysAdminUser> selectNotUsed();

}
