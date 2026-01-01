package cn.acheng1314.device.service;

import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.device.dto.voice.AddVoiceUseDTO;
import cn.acheng1314.device.dto.voice.VoiceUseLogPageDTO;
import cn.acheng1314.device.entity.DeviceVoiceUseLog;
import com.baomidou.mybatisplus.extension.service.IService;

public interface IDeviceVoiceUseLogService extends IService<DeviceVoiceUseLog> {
    ResponseWrap<PageVo<DeviceVoiceUseLog>> findPage(VoiceUseLogPageDTO dto);

    ResponseWrap<DeviceVoiceUseLog> addUseLog(AddVoiceUseDTO dto);
}
