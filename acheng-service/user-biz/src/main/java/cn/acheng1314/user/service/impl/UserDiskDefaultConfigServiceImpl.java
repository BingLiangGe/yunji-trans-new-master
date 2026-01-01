package cn.acheng1314.user.service.impl;

import cn.acheng1314.user.entity.UserDiskDefaultConfig;
import cn.acheng1314.user.mapper.UserDiskDefaultConfigMapper;
import cn.acheng1314.user.service.IUserDiskDefaultConfigService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

@Service("userDiskDefaultConfigService")
public class UserDiskDefaultConfigServiceImpl extends ServiceImpl<UserDiskDefaultConfigMapper, UserDiskDefaultConfig> implements IUserDiskDefaultConfigService {

}
