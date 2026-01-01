package cn.acheng1314.trans.service;

import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.trans.dto.DelTransLangDefaultDTO;
import cn.acheng1314.trans.dto.LangDefaultPageDTO;
import cn.acheng1314.trans.dto.TransLangDefaultDTO;
import cn.acheng1314.trans.dto.UpdateTransLangDefaultDTO;
import cn.acheng1314.trans.entity.TransLangDefault;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * 文本翻译语言默认通道表mybatis服务接口
 */
public interface ITransLangDefaultService extends IService<TransLangDefault> {
    ResponseWrap<TransLangDefault> getDefaultTransLang(Long fromId, Long toId, String region);

    ResponseWrap<Boolean> add(TransLangDefaultDTO dto) throws Exception;

    ResponseWrap<Boolean> update(UpdateTransLangDefaultDTO dto) throws Exception;

    ResponseWrap<Boolean> del(DelTransLangDefaultDTO dto) throws Exception;

    ResponseWrap<PageVo<TransLangDefault>> getPageList(LangDefaultPageDTO dto);
}
