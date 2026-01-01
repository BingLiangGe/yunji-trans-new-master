package cn.acheng1314.trans.service;

import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.trans.dto.*;
import cn.acheng1314.trans.entity.TransTtLog;
import cn.acheng1314.trans.vo.TransTtLogVO;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * tt日志服务接口
 */
public interface ITransTtLogService extends IService<TransTtLog> {
    ResponseWrap<Boolean> add(TransTTLogDTO dto) throws Exception;

    ResponseWrap<Boolean> del(DelTTLogDTO dto) throws Exception;

    ResponseWrap<Boolean> update(UpdateTTLogDTO dto) throws Exception;

    ResponseWrap<PageVo<TransTtLogVO>> getPageList(TTLogPageDTO dto);

    ResponseWrap<TransTtLog> getById(TransTTLogGetDTO ttLogGetDTO);
}
