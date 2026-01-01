package cn.acheng1314.user.mapper;

import cn.acheng1314.user.entity.User;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.springframework.stereotype.Repository;

@Repository
public interface UserMapper extends BaseMapper<User> {
    int deleteUser(Long id);
}
