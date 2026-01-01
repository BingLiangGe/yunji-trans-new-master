package cn.acheng1314.trans.service;

import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.trans.dto.TransCommonAnswerAddDTO;
import cn.acheng1314.trans.dto.TransCommonAnswerDeleteDTO;
import cn.acheng1314.trans.dto.TransCommonAnswerUpdateDTO;
import cn.acheng1314.trans.entity.TransCommonAnswer;
import com.baomidou.mybatisplus.extension.service.IService;

public interface ITransCommonAnswerService extends IService<TransCommonAnswer> {

    ResponseWrap<Void> update(TransCommonAnswerUpdateDTO dto);

    ResponseWrap<Void> add(TransCommonAnswerAddDTO dto);

    ResponseWrap<Void> delete(TransCommonAnswerDeleteDTO dto);
}
