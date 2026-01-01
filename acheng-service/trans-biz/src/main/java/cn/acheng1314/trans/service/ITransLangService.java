package cn.acheng1314.trans.service;

import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.trans.dto.*;
import cn.acheng1314.trans.entity.TransLang;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * 语种服务接口
 */
public interface ITransLangService extends IService<TransLang> {

    Boolean add(TransLangDTO dto) throws Exception;

    Boolean updateLang(UpdateTransLangDTO dto) throws Exception;

    ResponseWrap<Boolean> delLang(DelTransLangDTO dto) throws Exception;

    ResponseWrap<PageVo<TransLang>> getTransLangByPage(LangPageDTO dto);


    /**
     * 批量查询语言
     *
     * @param ids
     * @return
     */
    ResponseWrap<List<TransLang>> findListByfromIds(List<Long> ids);
}
