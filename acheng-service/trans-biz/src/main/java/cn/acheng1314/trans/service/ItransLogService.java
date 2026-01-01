package cn.acheng1314.trans.service;

import cn.acheng1314.trans.dto.TransLogDTO;
import cn.acheng1314.trans.entity.TransAsrLog;
import cn.acheng1314.trans.entity.TransTtLog;
import cn.acheng1314.trans.entity.TransTtsLog;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.UUID;

/**
 * 翻译日志接口
 */
public interface ItransLogService {

    default TransTtLog createTTLog(TransLogDTO dto) {
        TransTtLog log = new TransTtLog();
        log.setId(dto.getId());
        log.setFromId(dto.getFromId());
        log.setToId(dto.getToId());
        log.setRegion(dto.getRegion());
        log.setChannelId(dto.getChannelId());
        log.setContent(dto.getContent());
        log.setResult(dto.getResult());
        log.setTime(dto.getTime());
        log.setIp(dto.getIp());
        log.setDeviceId(dto.getDeviceId());
        log.setRemark(dto.getRemark());
        log.setSeq(dto.getSeq());
        log.setCreateTime(LocalDateTime.now());
        return log;
    }

    default TransTtsLog createTTSLog(TransLogDTO dto) {
        TransTtsLog log = new TransTtsLog();
        log.setId(dto.getId());
        log.setFromId(dto.getFromId());
        log.setToId(dto.getToId());
        log.setRegion(dto.getRegion());
        log.setChannelId(dto.getChannelId());
        log.setContent(dto.getContent());
        log.setTime(dto.getTime());
        log.setResult(dto.getResult());
        log.setIp(dto.getIp());
        log.setDeviceId(dto.getDeviceId());
        log.setRemark(dto.getRemark());
        log.setSeq(dto.getSeq());
        log.setCreateTime(LocalDateTime.now());
        return log;
    }

    default TransAsrLog createAsrLog(TransLogDTO dto) {
        TransAsrLog log = new TransAsrLog();
        log.setId(dto.getId());
        log.setFromId(dto.getFromId());
        log.setToId(dto.getToId());
        log.setRegion(dto.getRegion());
        log.setChannelId(dto.getChannelId());
        log.setContent(dto.getContent());
        log.setTime(dto.getTime());
        log.setResult(dto.getResult());
        log.setIp(dto.getIp());
        log.setDeviceId(dto.getDeviceId());
        log.setRemark(dto.getRemark());
        log.setSeq(dto.getSeq());
        log.setCreateTime(LocalDateTime.now());
        return log;
    }


    /**
     * tt日志
     *
     * @param dto
     */
    void translateLog(TransLogDTO dto);

    /**
     * tts日志
     *
     * @param dto
     */
    void ttsLog(TransLogDTO dto);

    /**
     * asr日志
     *
     * @param dto
     */
    void asrLog(TransLogDTO dto);
}
