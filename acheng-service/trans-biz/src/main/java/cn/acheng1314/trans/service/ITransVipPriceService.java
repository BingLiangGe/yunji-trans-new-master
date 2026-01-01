package cn.acheng1314.trans.service;

import cn.acheng1314.trans.entity.TransVipPrice;
import com.baomidou.mybatisplus.extension.service.IService;

public interface ITransVipPriceService extends IService<TransVipPrice> {

    void modifyPrice();
}
