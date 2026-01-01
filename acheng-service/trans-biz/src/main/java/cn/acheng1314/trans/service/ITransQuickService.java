package cn.acheng1314.trans.service;

import cn.acheng1314.trans.entity.TransQuick;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * @author snh
 * @description: TODO
 * @date 2022/4/15
 */
public interface ITransQuickService extends IService<TransQuick> {

    /**
     * 根据ID获取快捷用语
     * @param quickCode
     * @return
     */
    TransQuick getQuickById(String quickCode);
}
