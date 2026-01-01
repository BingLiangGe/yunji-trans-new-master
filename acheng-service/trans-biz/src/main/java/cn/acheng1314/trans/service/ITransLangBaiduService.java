package cn.acheng1314.trans.service;

import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.trans.dto.*;
import cn.acheng1314.trans.entity.TransLangBaidu;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * 百度语言mybatis服务接口
 */
public interface ITransLangBaiduService extends IService<TransLangBaidu> {
    ResponseWrap<Boolean> add(TransLangBaiduDTO dto) throws Exception;

    ResponseWrap<Boolean> update(UpdateTransLangBaiduDTO dto) throws Exception;

    ResponseWrap<Boolean> del(DelBaiduLangDTO dto) throws Exception;

    ResponseWrap<PageVo<TransLangBaidu>> getPageList(BaiduLangPageDTO dto);
}
