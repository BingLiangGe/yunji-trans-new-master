package cn.acheng1314.device.service;

import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.device.dto.voice.GetVoiceBalanceDTO;
import cn.acheng1314.device.dto.voice.ReduceVoiceBalanceDTO;
import cn.acheng1314.device.dto.voice.VoiceBalancePageDTO;
import cn.acheng1314.device.entity.DeviceVoiceBalance;
import cn.acheng1314.device.vo.DeviceVoiceBalancePageVo;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public interface IDeviceVoiceBalanceService extends IService<DeviceVoiceBalance> {
    ResponseWrap<DeviceVoiceBalance> addBalance(String deviceTag, BigDecimal time, Integer regionId, Integer timeLengt, Boolean isGive);

    ResponseWrap<PageVo<DeviceVoiceBalancePageVo>> findPage(VoiceBalancePageDTO dto);

    ResponseWrap<DeviceVoiceBalance> queryByTagAndChannel(GetVoiceBalanceDTO dto);

    ResponseWrap<List<DeviceVoiceBalance>> queryBalancesByTag(String deviceTag);

    /**
     * 减语音时长
     * @param dto
     * @return
     */
    ResponseWrap<DeviceVoiceBalance> reduceBalance(ReduceVoiceBalanceDTO dto);

    List<DeviceVoiceBalance> queryByTagAndRegionId(String deviceTag, Integer regionId);

    List<DeviceVoiceBalance> queryBalancesByTime(LocalDateTime localDateTime);
}
