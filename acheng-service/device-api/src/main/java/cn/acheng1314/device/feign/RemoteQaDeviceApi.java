package cn.acheng1314.device.feign;

import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.device.dto.*;
import cn.acheng1314.device.vo.QaDevicePageVO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

/**
 * Qa设备管理
 */
@FeignClient(contextId = "remoteQaDeviceApi", value = "acheng-device")
public interface RemoteQaDeviceApi {

    @PostMapping("/qa/device/page")
    ResponseWrap<PageVo<QaDevicePageVO>> page(@Validated @RequestBody QaDevicePageDTO dto);

    @PostMapping("/qa/device/add-batch")
    ResponseWrap<Void> addBatch(@Validated @RequestBody QaDeviceAddDTO dto);

    @PostMapping("/qa/device/update")
    ResponseWrap<Void> update(@Validated @RequestBody QaDeviceUpdateDTO dto);

    @PostMapping("/qa/device/release")
    ResponseWrap<Void> release(@Validated @RequestBody QaDeviceReleaseDTO dto);

    @PostMapping("/qa/device/check-release")
    ResponseWrap<List<QaDeviceReleaseSubDTO>> checkRelease(@Validated @RequestBody List<QaDeviceReleaseSubDTO> dto);

    @GetMapping("/qa/device/del/{id}")
    ResponseWrap<Void> del(@PathVariable("id") Long id);

    @GetMapping("/qa/device/check/{ble}/{ic}")
    ResponseWrap<Void> check(@PathVariable("ble") String ble, @PathVariable("ic") String ic);

    @PostMapping("/qa/device/update-ic")
    ResponseWrap<Void> updateIc(@Validated @RequestBody QaDeviceIcChangeDTO dto);

    @PostMapping("/qa/device/get-ble-ic")
    ResponseWrap<QaDeviceReleaseSubDTO> getBleIc(@Validated @RequestBody QaDeviceReleaseSubDTO dto);

}
