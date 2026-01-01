package cn.acheng1314.device.service;

import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.device.dto.voice.AddVoiceDTO;
import cn.acheng1314.device.dto.voice.VoiceBuyInfoPageDTO;
import cn.acheng1314.device.entity.VoiceBuyInfo;
import cn.acheng1314.device.vo.VoiceBuyDetail;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

public interface IVoiceBuyInfoService extends IService<VoiceBuyInfo> {

    ResponseWrap addBuyInfoAndBalance(AddVoiceDTO dto);

    VoiceBuyInfo addBuyInfo(AddVoiceDTO dto);

    ResponseWrap<PageVo<VoiceBuyDetail>> findPage(VoiceBuyInfoPageDTO dto);

    ResponseWrap<List<VoiceBuyInfo>> getBuyInfoByMealIds(List<Long> mealIds);

    VoiceBuyInfo queryBuyInfoByPayOrderId(Long payOrderId);
}
