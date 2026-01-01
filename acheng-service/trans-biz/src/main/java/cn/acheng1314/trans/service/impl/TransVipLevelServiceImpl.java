package cn.acheng1314.trans.service.impl;

import cn.acheng1314.trans.entity.TransVipLevel;
import cn.acheng1314.trans.mapper.TransVipLevelMapper;
import cn.acheng1314.trans.service.ITransVipLevelService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

@Service("transVipLevelService")
public class TransVipLevelServiceImpl extends ServiceImpl<TransVipLevelMapper, TransVipLevel> implements ITransVipLevelService {
}
