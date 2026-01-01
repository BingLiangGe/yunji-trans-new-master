package cn.acheng1314.trans.service.impl;

import cn.acheng1314.trans.entity.TransQuickConfig;
import cn.acheng1314.trans.mapper.TransQuickConfigMapper;
import cn.acheng1314.trans.service.TransQuickConfigService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author snh
 * @description: TODO
 * @date 2022/4/15
 */
@Service
public class TransQuickConfigServiceImpl extends ServiceImpl<TransQuickConfigMapper, TransQuickConfig> implements TransQuickConfigService {


    @Override
    public List<TransQuickConfig> selectAll() {
        List<TransQuickConfig> transQuickConfigs = baseMapper.selectList(null);
        return transQuickConfigs;
    }
}
