package cn.acheng1314.trans.service;

import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.trans.dto.DelMicrosoftLangDTO;
import cn.acheng1314.trans.dto.MicrosoftLangPageDTO;
import cn.acheng1314.trans.dto.TransLangMicrosoftDTO;
import cn.acheng1314.trans.dto.UpdateTransLangMicrosoftDTO;
import cn.acheng1314.trans.entity.TransLangMicrosoft;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * 微软语言表mybatis接口
 */
public interface ITransLangMicrosoftService extends IService<TransLangMicrosoft> {
    ResponseWrap<Boolean> add(TransLangMicrosoftDTO dto) throws Exception;

    ResponseWrap<Boolean> update(UpdateTransLangMicrosoftDTO dto) throws Exception;

    ResponseWrap<Boolean> del(DelMicrosoftLangDTO dto) throws Exception;

    ResponseWrap<PageVo<TransLangMicrosoft>> getPageList(MicrosoftLangPageDTO dto);
}
