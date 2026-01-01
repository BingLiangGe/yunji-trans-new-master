package cn.acheng1314.device.feign;

import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.device.dto.*;
import cn.acheng1314.device.entity.Device;
import cn.acheng1314.device.vo.*;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

/**
 * 设备服务
 */
@FeignClient(contextId = "remoteDeviceApi", value = "acheng-device")
public interface RemoteDeviceApi {

    /**
     * 根据渠道信息查询具体的设备列表，支持批量查询
     *
     * @param dto
     * @return
     */
    @PostMapping("/device/getDeviceByRegion")
    ResponseWrap<List<Device>> getDeviceByRegion(@Validated @RequestBody GetDeviceByRegionDTO dto);

    /**
     * 添加设备
     *
     * @param dto
     * @return
     */
    @PostMapping("/device/add")
    ResponseWrap<Void> add(@Validated @RequestBody DeviceDTO dto);


    /**
     * 修改设备
     *
     * @param dto
     * @return
     */
    @PostMapping("/device/update")
    ResponseWrap<Void> update(@Validated @RequestBody UpdateDeviceDTO dto);

    /**
     * 获取设备列表
     *
     * @param dto
     * @return
     */
    @PostMapping("/device/page/loginPage")
    ResponseWrap<PageVo<DeviceVO>> loginPage(@Validated @RequestBody DevicePageDTO dto);

    /**
     * 删除设备
     *
     * @param dto
     * @return
     */
    @PostMapping("/device/del")
    ResponseWrap<Void> del(@Validated @RequestBody DelDeviceDTO dto);


    @PostMapping("/device/changeRegion")
    @ApiOperation("切换渠道")
    ResponseWrap<Boolean> changeRegion(@Validated @RequestBody DeviceRegionDTO dto);

    @ApiOperation("批量入库")
    @PostMapping(value = "/device/addBatch")
    ResponseWrap<Void> addBatch(@Validated @RequestBody AddBatchDeviceDTO dto);

    @ApiOperation("根据设备编号集合获取设备信息")
    @PostMapping("/device/getDeviceByTags")
    ResponseWrap<List<Device>> getDeviceByTags(@Validated @RequestBody GetDeviceByTagsDTO dto);

    @ApiOperation("根据设备编号获取设备信息")
    @PostMapping("/device/getDeviceByTag")
    ResponseWrap<Device> getDeviceByTag(@Validated @RequestBody GetDeviceByTagDTO dto);


    @ApiOperation("模糊查询设备编号")
    @GetMapping("/device/matchDeviceByTag/{deviceTag}")
    ResponseWrap<List<Device>> matchDeviceByTag(@PathVariable("deviceTag") String deviceTag);

    /**
     * 批量添加设备优惠劵
     *
     * @return
     */
    @PostMapping("/device/coupon/addBatch")
    ResponseWrap<Void> addBatchCouponRel(@Validated @RequestBody AddBatchCouponRelDTO dto);

    /**
     * 根据渠道和设备类型查询
     */
    @PostMapping("/device/getDeviceByRegionIdAndType")
    ResponseWrap<List<Device>> getDeviceByRegionIdAndType(@Validated @RequestBody GetDeviceByRegionAndTypeDTO dto);

    /**
     * 获取设备优惠劵，语音包，本地网盘余额，以及国际网盘余额数据
     */
    @GetMapping("/device/getDeviceResourceByTag/{deviceTag}")
    ResponseWrap<DeviceResourceVO> getDeviceResourceByTag(@PathVariable("deviceTag") String deviceTag);

    /**
     * 查询优惠劵信息
     */
    @PostMapping("/device/getCouponList")
    ResponseWrap<List<CouponInfo>> getCouponList(@Validated @RequestBody GetCouponListDTO dto);

    /**
     * 获取配对设备
     * @param match
     * @return
     */
    @PostMapping("/device/getMatchDevice")
    ResponseWrap<ImResponse.Info> getMatchDevice(@RequestBody DeviceMatchDTO match);

    /**
     * 根据投屏码获取配对设备的信息
     * @param screenCode
     * @return
     */
    @PostMapping("/device/getMatchScreen/{screenCode}")
    ResponseWrap<DeviceMatchVO> getMatchDeviceByScreen(@PathVariable(name = "screenCode") String screenCode);

    /**
     * 根据设备号获取配对信息
     * @param deviceId
     * @return
     */
    @PostMapping("/device/getMatchDeviceByDeviceId/{deviceId}")
    DeviceMatchVO getMatchDeviceByDeviceId(@PathVariable(name = "deviceId") String deviceId);

}
