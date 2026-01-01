package cn.acheng1314.trans.service.impl;

import cn.acheng1314.trans.entity.TransQuickTarget;
import cn.acheng1314.trans.mapper.TransQuickTargetMapper;
import cn.acheng1314.trans.service.ITransQuickTargetService;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

/**
 * @author snh
 * @description: TODO
 * @date 2022/4/15
 */
@Service
public class TransQuickTargetServiceImpl extends ServiceImpl<TransQuickTargetMapper, TransQuickTarget> implements ITransQuickTargetService {


    @Override
    public TransQuickTarget getQuickTargetByQuickCodeAndLang(String quickCode, Integer langId) {
        TransQuickTarget transQuickTarget = baseMapper.selectOne(Wrappers.<TransQuickTarget>lambdaQuery()
                .eq(TransQuickTarget::getQuickCode, quickCode)
                .eq(TransQuickTarget::getLangId, langId));
        return transQuickTarget;
    }
}

