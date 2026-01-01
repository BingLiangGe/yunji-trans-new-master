package cn.acheng1314.device.service;

import cn.acheng1314.device.dto.QaDeviceIcChangeDTO;
import cn.acheng1314.device.entity.QaDevice;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * QA设备服务
 *
 * @author X-TAN
 */
public interface IQaDeviceService extends IService<QaDevice> {

    boolean changeIc(QaDeviceIcChangeDTO dto);
}
