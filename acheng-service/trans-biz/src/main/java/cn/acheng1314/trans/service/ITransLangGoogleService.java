package cn.acheng1314.trans.service;

import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.trans.dto.*;
import cn.acheng1314.trans.entity.TransLangGoogle;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * google语言mybatis 服务接口
 */
public interface ITransLangGoogleService extends IService<TransLangGoogle> {
    ResponseWrap<Boolean> add(TransLangGoogleDTO dto) throws Exception;

    ResponseWrap<Boolean> update(UpdateTransLangGoogleDTO dto) throws Exception;

    ResponseWrap<Boolean> del(DelGoogleLangDTO dto) throws Exception;

    ResponseWrap<PageVo<TransLangGoogle>> getPageList(GoogleLangPageDTO dto);
}
