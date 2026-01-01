package cn.acheng1314.device.service;

import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.device.dto.skydrive.AddSkydriveUseDTO;
import cn.acheng1314.device.dto.skydrive.SkydriveUseLogPageDTO;
import cn.acheng1314.device.entity.DeviceSkydriveUseLog;
import com.baomidou.mybatisplus.extension.service.IService;

public interface IDeviceSkydriveUseLogService extends IService<DeviceSkydriveUseLog> {
    ResponseWrap<PageVo<DeviceSkydriveUseLog>> findPage(SkydriveUseLogPageDTO dto);

    ResponseWrap<DeviceSkydriveUseLog> addSkydriveUse(AddSkydriveUseDTO dto);
}
