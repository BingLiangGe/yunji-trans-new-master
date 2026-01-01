package cn.acheng1314.trans.service.impl;

import cn.acheng1314.trans.entity.TransVipPrice;
import cn.acheng1314.trans.mapper.TransVipPriceMapper;
import cn.acheng1314.trans.service.ITransVipPriceService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

@Service("transVipPriceService")
public class TransVipPriceServiceImpl extends ServiceImpl<TransVipPriceMapper, TransVipPrice> implements ITransVipPriceService {

    @Override
    public void modifyPrice() {

    }
}
