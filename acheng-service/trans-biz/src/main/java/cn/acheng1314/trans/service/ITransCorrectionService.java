package cn.acheng1314.trans.service;

import cn.acheng1314.trans.entity.TransCorrectionRecord;
import cn.acheng1314.trans.enums.TranslationModeEnum;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * @Title:
 * @Author: X-TAN
 * @Date: 2020/6/12 13:51
 */
public interface ITransCorrectionService extends IService<TransCorrectionRecord> {

    /**
     * 通过翻译时间戳标识，获取翻译记录Id
     *
     * @param seqTimesamp
     * @param mode
     * @return
     */
    String getTransLogId(String seqTimesamp, TranslationModeEnum mode);

    String[] getTransLogText(String logId, TranslationModeEnum mode);
}
