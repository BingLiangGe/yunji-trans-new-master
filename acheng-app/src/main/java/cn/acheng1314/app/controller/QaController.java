package cn.acheng1314.app.controller;

import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.app.security.core.pojo.UserPrincipal;
import cn.acheng1314.device.dto.QaDeviceReleaseDTO;
import cn.acheng1314.device.dto.QaDeviceReleaseSubDTO;
import cn.acheng1314.device.feign.RemoteQaDeviceApi;
import cn.acheng1314.device.feign.RemoteQaDeviceTypeApi;
import cn.acheng1314.device.feign.RemoteQaFactoryApi;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/qa")
public class QaController {

    @Autowired
    private RemoteQaDeviceApi remoteQaDeviceApi;

    @Autowired
    private RemoteQaFactoryApi remoteQaFactoryApi;

    @Autowired
    private RemoteQaDeviceTypeApi remoteQaDeviceTypeApi;

    /**
     * 发布生产
     *
     * @param dto
     * @return
     */
    @PostMapping("/device/release")
    public ResponseWrap<Void> release(@Validated @RequestBody QaDeviceReleaseDTO dto, @AuthenticationPrincipal UserPrincipal userPrincipal) {
        dto.setReleaseOperator(userPrincipal.getUsername());
        return remoteQaDeviceApi.release(dto);
    }

    /**
     * 校验ic是否激活
     *
     * @param devises
     * @return
     */
    @PostMapping("/device/check-release")
    public ResponseWrap<List<QaDeviceReleaseSubDTO>> checkRelease(@Validated @RequestBody List<QaDeviceReleaseSubDTO> devises) {
        return remoteQaDeviceApi.checkRelease(devises);
    }

    /**
     * 检查工厂id是否正确
     *
     * @return
     */
    @GetMapping("/factory/check/{factoryId}")
    public ResponseWrap<Void> checkFactoryId(@PathVariable("factoryId") String factoryId) {
        return remoteQaFactoryApi.check(factoryId);
    }

    /**
     * 检查设备类型是否正确
     *
     * @return
     */
    @GetMapping("/device-type/check/{deviceTypeId}")
    public ResponseWrap<Void> checkDeviceTypeId(@PathVariable("deviceTypeId") String deviceTypeId) {
        return remoteQaDeviceTypeApi.check(deviceTypeId);
    }
}
