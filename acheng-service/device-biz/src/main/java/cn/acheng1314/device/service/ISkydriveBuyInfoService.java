package cn.acheng1314.device.service;

import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.device.dto.skydrive.AddSkydriveDTO;
import cn.acheng1314.device.dto.skydrive.SkydriveBuyInfoPageDTO;
import cn.acheng1314.device.entity.SkydriveBuyInfo;
import cn.acheng1314.device.vo.SkydriveBuyDetail;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

public interface ISkydriveBuyInfoService extends IService<SkydriveBuyInfo> {

    SkydriveBuyInfo addBuyInfo(AddSkydriveDTO dto);

    ResponseWrap<SkydriveBuyInfo> addSkydriveBuyInfoAndBalance(AddSkydriveDTO dto);

    ResponseWrap<PageVo<SkydriveBuyDetail>> findPage(SkydriveBuyInfoPageDTO dto);

    ResponseWrap<List<SkydriveBuyInfo>> getBuyInfoByMealIds(List<Long> mealIds);

    SkydriveBuyInfo queryBuyInfoByPayOrderId(Long payOrderId);
}
