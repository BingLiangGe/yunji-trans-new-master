package cn.acheng1314.trans.service;

import cn.acheng1314.trans.entity.TransQuickConfig;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * @author snh
 * @description: TODO
 * @date 2022/4/15
 */
public interface TransQuickConfigService extends IService<TransQuickConfig> {

    /**
     * 查询所有走快捷的语言列表
     * @return
     */
    List<TransQuickConfig> selectAll();

}
