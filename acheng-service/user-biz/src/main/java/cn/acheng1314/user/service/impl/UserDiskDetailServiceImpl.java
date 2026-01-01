package cn.acheng1314.user.service.impl;

import cn.acheng1314.user.entity.UserDiskDetail;
import cn.acheng1314.user.mapper.UserDiskDetailMapper;
import cn.acheng1314.user.service.IUserDiskDetailService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

@Service("userDiskLogService")
public class UserDiskDetailServiceImpl extends ServiceImpl<UserDiskDetailMapper, UserDiskDetail> implements IUserDiskDetailService {

}
