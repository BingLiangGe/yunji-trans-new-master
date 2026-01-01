package cn.acheng1314.trans.service;

import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.trans.dto.DelTTSDefaultDTO;
import cn.acheng1314.trans.dto.TransTtsDefaultDTO;
import cn.acheng1314.trans.dto.TtsDefaultPageDTO;
import cn.acheng1314.trans.entity.TransTtsDefault;
import cn.acheng1314.trans.enums.TranslationModeEnum;
import cn.acheng1314.trans.vo.AllSupportLangVO;
import cn.acheng1314.trans.vo.LangSupportVO;
import cn.acheng1314.trans.vo.TransChannelsVO;
import cn.acheng1314.trans.vo.TransTtsDefaultVO;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;
import java.util.Map;

/**
 * tts asr默认设置表接口
 */
public interface ITransLangTtsDefaultService extends IService<TransTtsDefault> {

    ResponseWrap<Map<TranslationModeEnum, List<TransChannelsVO>>> langChannelsSupport(Integer id);

    ResponseWrap<Void> add(TransTtsDefaultDTO dto);

    ResponseWrap<Void> update(TransTtsDefaultDTO dto);

    ResponseWrap<Void> del(DelTTSDefaultDTO dto);

    ResponseWrap<PageVo<TransTtsDefaultVO>> getPageList(TtsDefaultPageDTO dto);

    ResponseWrap<LangSupportVO> getLangSupport();

    List<AllSupportLangVO> getWangYouSupport();
}
