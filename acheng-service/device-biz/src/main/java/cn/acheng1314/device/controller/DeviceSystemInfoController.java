package cn.acheng1314.device.controller;

import acheng1314.cn.exceptions.ValidFailedException;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.device.dto.DeviceSystemInfoAddDTO;
import cn.acheng1314.device.dto.DeviceSystemInfoDTO;
import cn.acheng1314.device.dto.DeviceSystemInfoUpdateDTO;
import cn.acheng1314.device.entity.DeviceSystemInfo;
import cn.acheng1314.device.service.IDeviceSystemInfoService;
import cn.acheng1314.device.vo.DeviceSystemInfoQueryVO;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;

/**
 * 设备系统信息controller
 */
@RestController
@RequestMapping("device/system/info")
public class DeviceSystemInfoController {

    @Autowired
    private IDeviceSystemInfoService deviceSystemInfoService;

    /**
     * 根据设备号获取系统信息
     * @param dto
     * @return
     * @throws ValidFailedException
     */
    @PostMapping("getByDeviceTag")
    public ResponseWrap<DeviceSystemInfoQueryVO> getByDeviceTag(@RequestBody DeviceSystemInfoDTO dto) throws ValidFailedException {
        return ResponseWrap.<DeviceSystemInfoQueryVO>instance().ok(deviceSystemInfoService.getByDeviceTag(dto));
    }

    /**
     * 添加设备系统信息
     * @param dto
     * @return
     * @throws ValidFailedException
     */
    @PostMapping("add")
    public ResponseWrap<Void> add(@RequestBody @Valid DeviceSystemInfoAddDTO dto) throws ValidFailedException {
        deviceSystemInfoService.saveInfo(dto);
        return ResponseWrap.<Void>instance().ok();
    }

    /**
     * 更新设备系统信息
     * @param dto
     * @return
     */
    @PostMapping("update")
    public ResponseWrap<Void> update(@RequestBody DeviceSystemInfoUpdateDTO dto) {
        deviceSystemInfoService.update(Wrappers.<DeviceSystemInfo>lambdaUpdate()
                .eq(DeviceSystemInfo::getDeviceTag, dto.getDeviceTag())
                .set(DeviceSystemInfo::getOs, dto.getOs())
                .set(DeviceSystemInfo::getDeviceName, dto.getDeviceName())
                .set(DeviceSystemInfo::getBattery, dto.getBattery())
                .set(DeviceSystemInfo::getLinkMode, dto.getLinkMode()));
        return ResponseWrap.<Void>instance().ok();
    }
}
