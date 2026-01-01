package cn.acheng1314.device.service;

import acheng1314.cn.model.PageVo;
import cn.acheng1314.device.entity.DeviceSdkVersion;
import cn.acheng1314.device.vo.DeviceSdkVersionPageVO;
import cn.acheng1314.device.vo.DeviceSdkVersionVO;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * 设备sdk版本信息
 */
public interface IDeviceSdkVersionService extends IService<DeviceSdkVersion> {


    void addVersion(String version, Integer regionId);

    void updateVersion(Integer id);

    DeviceSdkVersionVO getByVersion(String version, Integer regionId);

    PageVo<DeviceSdkVersionPageVO> page(Integer pageNum, Integer pageSize);
}
