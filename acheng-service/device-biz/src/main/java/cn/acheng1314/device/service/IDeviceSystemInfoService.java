package cn.acheng1314.device.service;

import acheng1314.cn.exceptions.ValidFailedException;
import cn.acheng1314.device.dto.DeviceSystemInfoAddDTO;
import cn.acheng1314.device.dto.DeviceSystemInfoDTO;
import cn.acheng1314.device.entity.DeviceSystemInfo;
import cn.acheng1314.device.vo.DeviceSystemInfoQueryVO;
import com.baomidou.mybatisplus.extension.service.IService;

public interface IDeviceSystemInfoService extends IService<DeviceSystemInfo> {

    /**
     * 保存系统信息
     * @param dto
     * @throws ValidFailedException
     */
    void saveInfo(DeviceSystemInfoAddDTO dto) throws ValidFailedException;

    /**
     * 根据设备号获取信息
     * @param dto
     * @return
     * @throws ValidFailedException
     */
    DeviceSystemInfoQueryVO getByDeviceTag(DeviceSystemInfoDTO dto) throws ValidFailedException;

}
