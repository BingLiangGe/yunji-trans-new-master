package cn.acheng1314.device.service;

import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.device.dto.*;
import cn.acheng1314.device.entity.ActiveDevice;
import cn.acheng1314.device.entity.Device;
import cn.acheng1314.device.vo.ActiveDeviceVO;
import com.baomidou.mybatisplus.extension.service.IService;
import org.springframework.scheduling.annotation.Async;

import javax.servlet.http.HttpServletRequest;

/**
 * 用户设备，已激活设备
 *
 * @author cheng
 */
public interface IActiveDeviceService extends IService<ActiveDevice> {
    /**
     * 激活一下设备
     *
     * @param dto
     * @return
     */
    Boolean activeDevice(DoDeviceActiveDTO dto, Device device);

    Boolean bind(DeviceUserDTO dto);

    Boolean unbind(DeviceUserDTO dto);

    /**
     * 分页查询激活设备
     *
     * @param dto
     * @return
     */
    ResponseWrap<PageVo<ActiveDeviceVO>> pageActiveDevice(ActiveDevicePageDTO dto);

    /**
     * 切换已激活设备渠道
     *
     * @param dto
     * @return
     */
    ResponseWrap<Boolean> changeRegion(ActiveDeviceRegionDTO dto);

    ResponseWrap<Boolean> changeUse(ActiveDeviceUseDTO dto);

    ActiveDevice getDeviceByTag(GetDeviceByTagDTO dto);

    /**
     * 修改设备使用情况，并添加日志
     *
     * @param activeDevice
     * @return
     */
    ResponseWrap<Boolean> changeDeviceUseAndAddLog(ActiveDevice activeDevice);

    /**
     * 设备激活ip记录
     *
     * @param deviceTag
     * @param request
     */
    @Async
    void activeIpRecord(String deviceTag, HttpServletRequest request);
}
