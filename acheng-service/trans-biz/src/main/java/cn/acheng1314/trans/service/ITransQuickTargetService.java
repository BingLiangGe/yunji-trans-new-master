package cn.acheng1314.trans.service;

import cn.acheng1314.trans.entity.TransQuickTarget;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * @author snh
 * @description: TODO
 * @date 2022/4/15
 */
public interface ITransQuickTargetService extends IService<TransQuickTarget> {

    /**
     * 根据快捷code 跟 语言ID获取快捷语言的目标语言
     * @param quickCode
     * @param langId
     * @return
     */
    TransQuickTarget getQuickTargetByQuickCodeAndLang(String quickCode, Integer langId);
}
