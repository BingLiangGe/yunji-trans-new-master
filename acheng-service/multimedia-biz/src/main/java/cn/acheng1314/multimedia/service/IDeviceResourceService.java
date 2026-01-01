package cn.acheng1314.multimedia.service;

import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.multimedia.dto.DeviceResourceDTO;
import cn.acheng1314.multimedia.model.DeviceResource;
import com.baomidou.mybatisplus.extension.service.IService;

public interface IDeviceResourceService extends IService<DeviceResource> {

    ResponseWrap<PageVo<DeviceResource>> pageList(DeviceResourceDTO dto);

    ResponseWrap<Void> add(DeviceResourceDTO dto);

    ResponseWrap<Void> del(DeviceResourceDTO dto);

    ResponseWrap<Void> edit(DeviceResourceDTO dto);
}
