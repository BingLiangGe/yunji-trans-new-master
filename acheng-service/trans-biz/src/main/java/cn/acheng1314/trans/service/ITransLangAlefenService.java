package cn.acheng1314.trans.service;

import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.trans.dto.AlefenLangPageDTO;
import cn.acheng1314.trans.dto.DelAlefenLangDTO;
import cn.acheng1314.trans.dto.TransLangAlefenDTO;
import cn.acheng1314.trans.dto.UpdateTransLangAlefenDTO;
import cn.acheng1314.trans.entity.TransLangAlefen;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * alefen语言 mybatis 服务接口
 */
public interface ITransLangAlefenService extends IService<TransLangAlefen> {

    ResponseWrap<Boolean> add(TransLangAlefenDTO dto) throws Exception;

    ResponseWrap<Boolean> update(UpdateTransLangAlefenDTO dto) throws Exception;

    ResponseWrap<Boolean> del(DelAlefenLangDTO dto) throws Exception;

    ResponseWrap<PageVo<TransLangAlefen>> getPageList(AlefenLangPageDTO dto);

}
