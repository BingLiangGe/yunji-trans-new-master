package cn.acheng1314.trans.service;

import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.trans.dto.DelNiuLangDTO;
import cn.acheng1314.trans.dto.NiuLangPageDTO;
import cn.acheng1314.trans.dto.TransLangNiuDTO;
import cn.acheng1314.trans.dto.UpdateTransLangNiuDTO;
import cn.acheng1314.trans.entity.TransLangNiu;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * 小牛语言表接口
 */
public interface ITransLangNiuService extends IService<TransLangNiu> {
    ResponseWrap<Boolean> add(TransLangNiuDTO dto) throws Exception;

    ResponseWrap<Boolean> update(UpdateTransLangNiuDTO dto) throws Exception;

    ResponseWrap<Boolean> del(DelNiuLangDTO dto) throws Exception;

    ResponseWrap<PageVo<TransLangNiu>> getPageList(NiuLangPageDTO dto);
}
