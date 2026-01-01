package cn.acheng1314.trans.service;


import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.trans.dto.TransCommonSystemDTO;
import cn.acheng1314.trans.entity.TransCommonSystem;
import com.baomidou.mybatisplus.extension.service.IService;

public interface ITransCommonSystemService extends IService<TransCommonSystem> {

    ResponseWrap page(TransCommonSystemDTO dto);

    ResponseWrap add(TransCommonSystemDTO dto);

    ResponseWrap edit(TransCommonSystemDTO dto);

    ResponseWrap delete(TransCommonSystemDTO dto);
}
