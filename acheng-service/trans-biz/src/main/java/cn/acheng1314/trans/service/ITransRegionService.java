package cn.acheng1314.trans.service;

import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.trans.dto.DelTransRegionDTO;
import cn.acheng1314.trans.dto.TransRegionDTO;
import cn.acheng1314.trans.dto.TransRegionPageDTO;
import cn.acheng1314.trans.dto.UpdateTransRegionDTO;
import cn.acheng1314.trans.entity.TransRegion;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * 区域服务
 */
public interface ITransRegionService extends IService<TransRegion> {
    ResponseWrap<Boolean> add(TransRegionDTO dto) throws Exception;

    ResponseWrap<Boolean> del(DelTransRegionDTO dto) throws Exception;

    ResponseWrap<Boolean> update(UpdateTransRegionDTO dto) throws Exception;

    ResponseWrap<PageVo<TransRegion>> getPageList(TransRegionPageDTO dto);
}
