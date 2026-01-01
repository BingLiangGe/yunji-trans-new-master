package cn.acheng1314.operator.service;

import cn.acheng1314.device.dto.AppShareDTO;
import cn.acheng1314.device.vo.DeviceCloudFileVO;
import cn.acheng1314.operator.entity.AppShare;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

public interface IAppShareService extends IService<AppShare> {
    AppShare createShare(AppShareDTO dto);

    List<DeviceCloudFileVO> getFile(String shareId);
}
