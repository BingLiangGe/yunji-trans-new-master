package cn.acheng1314.trans.service;

import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.trans.dto.*;
import cn.acheng1314.trans.entity.TransAsrLog;
import cn.acheng1314.trans.vo.TransTtLogVO;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * asr日志服务接口
 */
public interface ITransAsrLogService extends IService<TransAsrLog> {
    ResponseWrap<Boolean> add(TransAsrLogDTO dto) throws Exception;

    ResponseWrap<Boolean> del(DelAsrLogDTO dto) throws Exception;

    ResponseWrap<Boolean> update(UpdateTransAsrLogDTO dto) throws Exception;

    ResponseWrap<PageVo<TransTtLogVO>> getPageList(AsrLogPageDTO dto);

    ResponseWrap<TransAsrLog> getById(TransASRLogGetDTO asrLogGetDTO);
}
