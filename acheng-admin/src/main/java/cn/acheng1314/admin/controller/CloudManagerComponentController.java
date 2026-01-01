package cn.acheng1314.admin.controller;

import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.device.dto.DeviceServeOrAbilityPageDTO;
import cn.acheng1314.device.dto.DeviceServicePageDTO;
import cn.acheng1314.device.entity.CloudManagerComponent;
import cn.acheng1314.device.entity.DeviceAbility;
import cn.acheng1314.device.entity.DeviceServe;
import cn.acheng1314.device.feign.RemoteCloudManagerComponentApi;
import cn.acheng1314.device.vo.CloudManagerComponentServiceVO;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("cloud/manager/component")
public class CloudManagerComponentController {

    @Autowired
    private RemoteCloudManagerComponentApi remoteCloudManagerComponentApi;

    /**
     * 获取设备渠道服务列表
     *
     * @param dto
     * @return
     */
    @PostMapping("getPage")
    public ResponseWrap<Page<CloudManagerComponentServiceVO>> getPage(@RequestBody DeviceServicePageDTO dto) {
        return remoteCloudManagerComponentApi.getPage(dto);
    }

    /**
     * 增加型号渠道服务配置
     *
     * @param cloudManagerComponent
     * @return
     */
    @PostMapping("addInfo")
    public ResponseWrap<Void> addInfo(@RequestBody CloudManagerComponent cloudManagerComponent) {
        remoteCloudManagerComponentApi.addInfo(cloudManagerComponent);
        return ResponseWrap.<Void>instance().ok();
    }

    /**
     * 获取设备服务列表
     *
     * @param dto
     * @return
     */
    @PostMapping("getDeviceServePage")
    public ResponseWrap<IPage<DeviceServe>> getDeviceServePage(@RequestBody DeviceServeOrAbilityPageDTO dto) {
        return remoteCloudManagerComponentApi.getDeviceServePage(dto);
    }

    /**
     * 获取设备能力列表
     *
     * @param dto
     * @return
     */
    @PostMapping("getAbilityPage")
    public ResponseWrap<IPage<DeviceAbility>> getAbilityPage(@RequestBody DeviceServeOrAbilityPageDTO dto) {
        return remoteCloudManagerComponentApi.getAbilityPage(dto);
    }
}
