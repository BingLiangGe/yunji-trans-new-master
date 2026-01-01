package cn.acheng1314.trans.service.impl;

import cn.acheng1314.trans.dto.TransLogDTO;
import cn.acheng1314.trans.entity.TransAsrLog;
import cn.acheng1314.trans.entity.TransTtLog;
import cn.acheng1314.trans.entity.TransTtsLog;
import cn.acheng1314.trans.service.ITransAsrLogService;
import cn.acheng1314.trans.service.ITransTtLogService;
import cn.acheng1314.trans.service.ITransTtsLogService;
import cn.acheng1314.trans.service.ItransLogService;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.sql.Wrapper;

/**
 * 翻译日志服务
 */
@Service
@Slf4j
public class TransLogServiceImpl implements ItransLogService {

    @Autowired
    private ITransTtsLogService transTtsLogService;

    @Autowired
    private ITransAsrLogService transAsrLogService;

    @Autowired
    private ITransTtLogService transTtLogService;

    /**
     * 文本翻译日志
     *
     * @param dto
     */
    @Override
    @Async
    public void translateLog(TransLogDTO dto) {
        TransTtLog one = transTtLogService.getOne(Wrappers.<TransTtLog>lambdaQuery().eq(TransTtLog::getSeq, dto.getSeq()));
        if (null == one) {
            transTtLogService.save(this.createTTLog(dto));
        } else {
            log.info("TT翻译记录，seq：{}，已经存在，本次翻译信息日志为:{}", dto.getSeq(), JSON.toJSONString(dto));
        }
    }

    /**
     * tts翻译日志
     *
     * @param dto
     */
    @Override
    @Async
    public void ttsLog(TransLogDTO dto) {
        TransTtsLog one = transTtsLogService.getOne(Wrappers.<TransTtsLog>lambdaQuery().eq(TransTtsLog::getSeq, dto.getSeq()));
        if (null == one) {
            transTtsLogService.save(this.createTTSLog(dto));
        } else {
            log.info("TTS翻译记录，seq：{}，已经存在，本次翻译信息日志为:{}", dto.getSeq(), JSON.toJSONString(dto));
        }
    }

    /**
     * asr日志
     *
     * @param dto
     */
    @Override
    @Async
    public void asrLog(TransLogDTO dto) {
        TransAsrLog one = transAsrLogService.getOne(Wrappers.<TransAsrLog>lambdaQuery().eq(TransAsrLog::getSeq, dto.getSeq()));
        if (null == one) {
            transAsrLogService.save(this.createAsrLog(dto));
        } else {
            log.info("ASR翻译记录，seq：{}，已经存在，本次翻译信息日志为:{}", dto.getSeq(), JSON.toJSONString(dto));
        }
    }

}
