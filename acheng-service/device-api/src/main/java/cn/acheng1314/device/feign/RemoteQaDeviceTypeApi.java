package cn.acheng1314.device.feign;

import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.device.dto.QaDeviceTypeAddDTO;
import cn.acheng1314.device.dto.QaDeviceTypePageDTO;
import cn.acheng1314.device.dto.QaDeviceTypeUpdateDTO;
import cn.acheng1314.device.vo.QaDeviceTypeListVO;
import cn.acheng1314.device.vo.QaDeviceTypePageVO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

/**
 * QA设备类型
 */
@FeignClient(contextId = "remoteQaDeviceTypeApi", value = "acheng-device")
public interface RemoteQaDeviceTypeApi {

    /**
     * 分页查询
     *
     * @param dto
     * @return
     */
    @PostMapping("/qa/device-type/page")
    ResponseWrap<PageVo<QaDeviceTypePageVO>> page(@Validated @RequestBody QaDeviceTypePageDTO dto);

    /**
     * 创建设备类型
     *
     * @param dto
     * @return
     */
    @PostMapping("/qa/device-type/create")
    ResponseWrap<Void> create(@Validated @RequestBody QaDeviceTypeAddDTO dto);


    /**
     * 修改设备类型
     *
     * @param dto
     * @return
     */
    @PostMapping("/qa/device-type/update")
    ResponseWrap<Void> update(@Validated @RequestBody QaDeviceTypeUpdateDTO dto);

    /**
     * 获取设备类型列表
     *
     * @return
     */
    @GetMapping("/qa/device-type/list")
    ResponseWrap<List<QaDeviceTypeListVO>> list();

    /**
     * 检查设备类型是否存在
     *
     * @param deviceTypeId
     * @return
     */
    @GetMapping("/qa/device-type/check/{deviceTypeId}")
    ResponseWrap<Void> check(@PathVariable("deviceTypeId") String deviceTypeId);

    /**
     * 删除设备类型
     *
     * @param deviceTypeId
     * @return
     */
    @GetMapping("/qa/device-type/del/{deviceTypeId}")
    ResponseWrap<Void> del(@PathVariable("deviceTypeId") String deviceTypeId);
}
