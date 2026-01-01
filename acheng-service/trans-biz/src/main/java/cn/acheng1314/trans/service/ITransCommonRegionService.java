package cn.acheng1314.trans.service;

import acheng1314.cn.exceptions.ValidFailedException;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.trans.dto.TransCommonSystemDTO;
import cn.acheng1314.trans.entity.TransCommonRegion;
import com.baomidou.mybatisplus.extension.service.IService;

public interface ITransCommonRegionService extends IService<TransCommonRegion> {

    ResponseWrap list(TransCommonSystemDTO dto);

    ResponseWrap pageList(TransCommonSystemDTO dto);

    ResponseWrap update(TransCommonSystemDTO dto) throws ValidFailedException;

    ResponseWrap add(TransCommonSystemDTO dto) throws ValidFailedException;

    ResponseWrap del(TransCommonSystemDTO dto) throws ValidFailedException;

}
