package cn.acheng1314.trans.service;

import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.trans.dto.*;
import cn.acheng1314.trans.entity.TransLangYoudao;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * 有道语言表接口
 */
public interface ITransLangYoudaoService extends IService<TransLangYoudao> {
    ResponseWrap<Boolean> add(TransLangYoudaoDTO dto) throws Exception;

    ResponseWrap<Boolean> update(UpdateTransLangYoudaoDTO dto) throws Exception;

    ResponseWrap<Boolean> del(DelYoudaoLangDTO dto) throws Exception;

    ResponseWrap<PageVo<TransLangYoudao>> getPageList(YoudaoLangPageDTO dto);
}
