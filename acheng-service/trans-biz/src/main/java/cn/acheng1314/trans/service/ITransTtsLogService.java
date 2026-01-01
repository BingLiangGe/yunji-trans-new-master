package cn.acheng1314.trans.service;

import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.trans.dto.*;
import cn.acheng1314.trans.entity.TransTtsLog;
import cn.acheng1314.trans.vo.TransTtLogVO;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * tts日志服务接口
 */
public interface ITransTtsLogService extends IService<TransTtsLog> {
    ResponseWrap<Boolean> add(TransTtsLogDTO dto) throws Exception;

    ResponseWrap<Boolean> del(DelTTSLogDTO dto) throws Exception;

    ResponseWrap<Boolean> update(UpdateTtsLogDTO dto) throws Exception;

    ResponseWrap<PageVo<TransTtLogVO>> getPageList(TtsLogPageDTO dto);

    ResponseWrap<TransTtsLog> getById(TransTTLogGetDTO ttLogGetDTO);
}
