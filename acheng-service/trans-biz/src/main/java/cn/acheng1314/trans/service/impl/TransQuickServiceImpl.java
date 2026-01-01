package cn.acheng1314.trans.service.impl;

import cn.acheng1314.trans.entity.TransQuick;
import cn.acheng1314.trans.mapper.TransQuickMapper;
import cn.acheng1314.trans.service.ITransQuickService;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

/**
 * @author snh
 * @description: TODO
 * @date 2022/4/15
 */
@Service
public class TransQuickServiceImpl extends ServiceImpl<TransQuickMapper, TransQuick> implements ITransQuickService {

    @Override
    public TransQuick getQuickById(String quickCode) {
        TransQuick transQuick = baseMapper.selectOne(Wrappers.<TransQuick>lambdaQuery().eq(TransQuick::getQuickCode, quickCode));
        return transQuick;
    }
}
