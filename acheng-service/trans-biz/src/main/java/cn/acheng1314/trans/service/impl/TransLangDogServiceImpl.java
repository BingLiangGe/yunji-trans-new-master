package cn.acheng1314.trans.service.impl;

import cn.acheng1314.trans.entity.TransLangDog;
import cn.acheng1314.trans.mapper.TransLangDogMapper;
import cn.acheng1314.trans.service.ITransLangDogService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

@Service("transLangDogService")
public class TransLangDogServiceImpl extends ServiceImpl<TransLangDogMapper, TransLangDog> implements ITransLangDogService {
}
