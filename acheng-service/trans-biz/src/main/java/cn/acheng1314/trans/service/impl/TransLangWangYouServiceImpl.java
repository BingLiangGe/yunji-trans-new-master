package cn.acheng1314.trans.service.impl;

import cn.acheng1314.trans.entity.TransLangWangYou;
import cn.acheng1314.trans.mapper.TransLangWangYouMapper;
import cn.acheng1314.trans.service.ITransLangWangYouService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

@Service("transLangWangYouService")
public class TransLangWangYouServiceImpl extends ServiceImpl<TransLangWangYouMapper, TransLangWangYou> implements ITransLangWangYouService {
}
