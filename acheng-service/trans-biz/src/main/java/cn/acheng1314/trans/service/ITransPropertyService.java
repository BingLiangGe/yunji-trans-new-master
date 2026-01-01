package cn.acheng1314.trans.service;

import cn.acheng1314.trans.dto.TransPropertyPageDTO;
import cn.acheng1314.trans.entity.TransProperty;
import com.baomidou.mybatisplus.core.metadata.IPage;

import java.util.List;

/**
 * 服务源参数配置服务类
 */
public interface ITransPropertyService {

    TransProperty selectById(Integer id);

    void add(TransProperty model);

    void update(TransProperty model);

    void deleteById(Integer id);

    IPage<TransProperty> pageList(TransPropertyPageDTO dto);

    List<TransProperty> queryNotExpiredList();

}
