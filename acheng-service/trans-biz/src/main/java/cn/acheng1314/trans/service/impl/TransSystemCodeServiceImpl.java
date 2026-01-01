package cn.acheng1314.trans.service.impl;

import cn.acheng1314.trans.entity.TransSystemCode;
import cn.acheng1314.trans.mapper.TransSystemCodeMapper;
import cn.acheng1314.trans.service.ITransSystemCodeService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

@Service("transSystemCode")
public class TransSystemCodeServiceImpl extends ServiceImpl<TransSystemCodeMapper, TransSystemCode> implements ITransSystemCodeService {
}
