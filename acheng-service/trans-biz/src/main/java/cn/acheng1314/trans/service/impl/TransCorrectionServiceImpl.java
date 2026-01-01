package cn.acheng1314.trans.service.impl;

import acheng1314.cn.exceptions.ParamsException;
import acheng1314.cn.util.Assert;
import cn.acheng1314.trans.entity.TransAsrLog;
import cn.acheng1314.trans.entity.TransCorrectionRecord;
import cn.acheng1314.trans.entity.TransTtLog;
import cn.acheng1314.trans.mapper.TransCorrectionRecordMapper;
import cn.acheng1314.trans.service.ITransAsrLogService;
import cn.acheng1314.trans.service.ITransCorrectionService;
import cn.acheng1314.trans.service.ITransTtLogService;
import cn.acheng1314.trans.enums.TranslationModeEnum;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @Title:
 * @Author: X-TAN
 * @Date: 2020/6/12 13:51
 */
@Slf4j
@Service
public class TransCorrectionServiceImpl extends ServiceImpl<TransCorrectionRecordMapper, TransCorrectionRecord> implements ITransCorrectionService {

    @Autowired
    private ITransAsrLogService transAsrLogService;

    @Autowired
    private ITransTtLogService transTtLogService;

    @Override
    public String getTransLogId(String seq, TranslationModeEnum mode) {
        log.info("翻译反馈记录保存,seq:{}, type:{}", seq, mode.name());
        switch (mode) {
            case ASR: {
                TransAsrLog transAsrLog = transAsrLogService.getOne(Wrappers.<TransAsrLog>lambdaQuery().eq(TransAsrLog::getSeq, seq));
                Assert.isNull(transAsrLog, mode + "类型的seq错误，找不到翻译记录");
                return transAsrLog.getId();
            }
            case TT: {
                TransTtLog transTtLog = transTtLogService.getOne(Wrappers.<TransTtLog>lambdaQuery().eq(TransTtLog::getSeq, seq));
                Assert.isNull(transTtLog, mode + "类型的seq错误，找不到翻译记录");
                return transTtLog.getId();
            }
            default: {
                throw new ParamsException(String.format("传入的%s类型错误,暂不支持该类型", mode));
            }
        }
    }

    @Override
    public String[] getTransLogText(String logId, TranslationModeEnum mode) {
        switch (mode) {
            case ASR: {
                TransAsrLog transAsrLog = transAsrLogService.getById(logId);
                Assert.isNull(transAsrLog, mode + "类型的seq错误，找不到翻译记录");
                return new String[]{transAsrLog.getContent(), transAsrLog.getResult()};
            }
            case TT: {
                TransTtLog transTtLog = transTtLogService.getById(logId);
                Assert.isNull(transTtLog, mode + "类型的seq错误，找不到翻译记录");
                return new String[]{transTtLog.getContent(), transTtLog.getResult()};
            }
            default: {
                throw new ParamsException(String.format("传入的%s类型错误,暂不支持该类型", mode));
            }
        }
    }

}
