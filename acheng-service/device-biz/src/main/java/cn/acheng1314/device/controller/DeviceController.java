package cn.acheng1314.device.controller;

import acheng1314.cn.exceptions.ValidFailedException;
import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.device.dto.*;
import cn.acheng1314.device.entity.Device;
import cn.acheng1314.device.service.ICloudManagerDeviceMatchService;
import cn.acheng1314.device.service.IDeviceService;
import cn.acheng1314.device.service.IDevicesMatchService;
import cn.acheng1314.device.vo.*;
import cn.acheng1314.multimedia.model.DeviceResource;
import cn.acheng1314.operator.dto.GetSkydriveMealByTypeDTO;
import cn.acheng1314.operator.entity.SkydriveMeal;
import cn.acheng1314.operator.entity.VoiceMeal;
import cn.acheng1314.operator.feign.RemoteSkydriveMealApi;
import cn.acheng1314.operator.feign.RemoteVoiceMealApi;
import cn.acheng1314.region.vo.ProviderVO;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.util.CollectionUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/device")
@Api(description = "设备相关处理接口")
@Slf4j
public class DeviceController {

    @Autowired
    private IDeviceService deviceService;

    @Autowired
    private IDevicesMatchService devicesMatchService;

    @Autowired
    private RemoteSkydriveMealApi remoteSkydriveMealApi;

    @Autowired
    private RemoteVoiceMealApi remoteVoiceMealApi;

    @Autowired
    private ICloudManagerDeviceMatchService cloudManagerDeviceMatchService;

    @SneakyThrows
    @PostMapping("/add")
    @ApiOperation(value = "添加设备")
    public ResponseWrap<Void> add(@Validated @RequestBody DeviceDTO dto) {
        if (null != dto.getId()) {
            return ResponseWrap.<Void>instance().initHttpCode(HttpStatus.BAD_REQUEST, "添加设备失败，添加设备不应有ID！");
        }
        Boolean putResult = deviceService.add(dto);
        if (putResult) {
            return ResponseWrap.<Void>instance().ok();
        }
        return ResponseWrap.<Void>instance().initHttpCode(HttpStatus.BAD_REQUEST, "添加设备失败！");
    }

    @SneakyThrows
    @PostMapping("/update")
    @ApiOperation(value = "修改设备，提供设备类型、批号、说明、入库时间修改")
    public ResponseWrap<Void> update(@Validated @RequestBody UpdateDeviceDTO dto) {
        if (null == dto.getId()) {
            return ResponseWrap.<Void>instance().initHttpCode(HttpStatus.BAD_REQUEST, "修改设备失败，修改设备应有ID！");
        }
        Boolean putResult = deviceService.updateDevice(dto);
        if (putResult) {
            return ResponseWrap.<Void>instance().ok();
        }
        return ResponseWrap.<Void>instance().initHttpCode(HttpStatus.BAD_REQUEST, "修改设备失败！");
    }

    @SneakyThrows
    @PostMapping("/del")
    @ApiOperation(value = "删除设备")
    public ResponseWrap<Void> del(@Validated @RequestBody DelDeviceDTO dto) {
        if (CollectionUtils.isEmpty(dto.getIds())) {
            return ResponseWrap.<Void>instance().initHttpCode(HttpStatus.BAD_REQUEST, "删除设备失败，删除设备应有ID！");
        }
        Boolean putResult = deviceService.delDevice(dto);
        if (putResult) {
            return ResponseWrap.<Void>instance().ok();
        }
        return ResponseWrap.<Void>instance().initHttpCode(HttpStatus.BAD_REQUEST, "删除设备失败！");
    }

    @SneakyThrows
    @PostMapping("/page/loginPage")
    @ApiOperation(value = "入库设备分页查询")
    public ResponseWrap<PageVo<DeviceVO>> loginPage(@Validated @RequestBody DevicePageDTO dto) {
        return deviceService.devicePage(dto);
    }

    /**
     * 根据渠道查询设备，支持批量
     */
    @PostMapping("/getDeviceByRegion")
    @ApiOperation(value = "根据渠道查询设备，支持批量")
    public ResponseWrap<List<Device>> getDeviceByRegion(@Validated @RequestBody GetDeviceByRegionDTO dto) {
        if (CollectionUtils.isEmpty(dto.getRegionIds())) {
            return ResponseWrap.<List<Device>>instance().initHttpCode(HttpStatus.BAD_REQUEST, "请确认渠道信息是否正确！");
        }
        List<Device> devices = deviceService.getDeviceByRegion(dto);
        if (CollectionUtils.isEmpty(devices)) {
            return ResponseWrap.<List<Device>>instance().notFound();
        }
        return ResponseWrap.<List<Device>>instance().wrap(devices, "查找设备成功！");
    }

    @PostMapping("/changeRegion")
    @ApiOperation("切换渠道")
    public ResponseWrap<Boolean> changeRegion(@Validated @RequestBody DeviceRegionDTO dto) {
        return deviceService.changeRegionById(dto);
    }

    @ApiOperation("获取服务商")
    @PostMapping("/getConfig")
    public ResponseWrap<ProviderVO> getServiceProvider(@Validated @RequestBody InitDeviceDTO dto) {
        return deviceService.getServiceProvider(dto);
    }

    @SneakyThrows
    @ApiOperation("批量入库")
    @PostMapping(value = "/addBatch")
    public ResponseWrap<Void> addBatch(@Validated @RequestBody AddBatchDeviceDTO dto) {
        return deviceService.addBatch(dto);
    }

    @ApiOperation("根据设备编号集合获取设备信息")
    @PostMapping("/getDeviceByTags")
    public ResponseWrap<List<Device>> getDeviceByTags(@Validated @RequestBody GetDeviceByTagsDTO dto) {
        if (CollectionUtils.isEmpty(dto.getDeviceTags())) {
            return ResponseWrap.<List<Device>>instance().initHttpCode(HttpStatus.BAD_REQUEST, "设备编号不能为空！");
        }
        return deviceService.getDeviceByTags(dto);
    }

    @ApiOperation("根据设备编号获取设备信息")
    @PostMapping("/getDeviceByTag")
    public ResponseWrap<Device> getDeviceByTag(@Validated @RequestBody GetDeviceByTagDTO dto) {
        if (StringUtils.isBlank(dto.getDeviceTag())) {
            return ResponseWrap.<Device>instance().initHttpCode(HttpStatus.BAD_REQUEST, "设备编号不能为空！");
        }
        Device device = deviceService.getOne(Wrappers.<Device>lambdaQuery().eq(Device::getTag, dto.getDeviceTag()));
        return ResponseWrap.<Device>instance().ok(device, "查询成功");
    }

    @ApiOperation("模糊查询设备编号")
    @GetMapping("/matchDeviceByTag/{deviceTag}")
    public ResponseWrap<List<Device>> matchDeviceByTag(@PathVariable("deviceTag") String deviceTag) {
        List<Device> devices = deviceService.matchDeviceByTag(deviceTag);
        if (CollectionUtils.isEmpty(devices)) {
            devices = new ArrayList<>();
        }
        return ResponseWrap.<List<Device>>instance().ok(devices, "查询成功！");
    }

    /**
     * 获取im消息
     *
     * @param match
     * @return
     * @throws ValidFailedException
     */
    @PostMapping("/getImInfo")
    public ResponseWrap<ImResponse.Info> getImInfo(@RequestBody DeviceMatchDTO match) throws ValidFailedException {
        return ResponseWrap.<ImResponse.Info>instance().wrap(devicesMatchService.getImInfo(match.getDeviceId()), "成功");
    }

    /**
     * 获取im消息
     *
     * @param match
     * @return
     * @throws ValidFailedException
     */
    @PostMapping("/refreshImInfo")
    public ResponseWrap<ImResponse.Info> refreshImInfo(@RequestBody DeviceMatchDTO match) throws ValidFailedException {
        return ResponseWrap.<ImResponse.Info>instance().wrap(devicesMatchService.refreshImInfo(match.getDeviceId()), "成功");
    }


    /**
     * 设备配对码
     *
     * @param match
     * @return
     */
    @SneakyThrows
    @PostMapping("/getPairCode")
    public ResponseWrap<String> getPairCode(@RequestBody DeviceMatchDTO match) {

        String code = devicesMatchService.getMatchPairCode(match.getDeviceId());

        return ResponseWrap.<String>instance().wrap(code, "成功");
    }

    /**
     * 匹配配对码
     *
     * @param match
     * @return
     */
    @SneakyThrows
    @PostMapping("/matchPair")
    public ResponseWrap<String> matchPair(@RequestBody DeviceMatchDTO match) {
        String deviceImei = devicesMatchService.matchPair(match.getDeviceId(), match.getCode(), match.getMatchCode());
        return ResponseWrap.<String>instance().wrap(deviceImei, "成功");
    }

    /**
     * 确认配匹
     *
     * @param match
     * @return
     */
    @SneakyThrows
    @PostMapping("/confirmMatch")
    public ResponseWrap<Void> confirmMatch(@Validated @RequestBody DeviceMatchDTO match) {
        boolean result = devicesMatchService.confirmPair(match.getDeviceId(), match.getCode(), match.getMatchDeviceId(), match.getMatchCode());

        if (result) {
            return ResponseWrap.<Void>instance().ok();
        }

        return ResponseWrap.<Void>instance().initHttpCode(HttpStatus.BAD_REQUEST, "匹配失败");
    }

    @PostMapping("/roleSwap")
    public ResponseWrap<Void> deviceRoleSwap(@Validated @RequestBody DeviceRoleSwapDTO dto) {
        boolean result = devicesMatchService.deviceRoleSwap(dto.getMasterDevice(), dto.getSlaveDevice());
        if (result) {
            return ResponseWrap.<Void>instance().ok();
        }
        return ResponseWrap.<Void>instance().initHttpCode(HttpStatus.BAD_REQUEST, "交换失败");
    }

    /**
     * 获取配对设备
     *
     * @param match
     * @return
     */
    @SneakyThrows
    @PostMapping("/getMatchDevice")
    public ResponseWrap<ImResponseInfo> getMatchDevice(@RequestBody DeviceMatchDTO match) {
        ImResponseInfo info = devicesMatchService.getMatchPairDevice(match.getDeviceId());
        return ResponseWrap.<ImResponseInfo>instance().wrap(info, "成功");
    }

    @PostMapping("/getMatchDeviceByDeviceId/{deviceId}")
    public DeviceMatchVO getMatchDeviceByDeviceId(@PathVariable(name = "deviceId") String deviceId){
        return devicesMatchService.getMatchDeviceByDeviceId(deviceId);
    }

    /**
     * 根据投屏码获取配对设备信息
     * @param screenCode
     * @return
     */
    @PostMapping("/getMatchScreen/{screenCode}")
    public ResponseWrap<DeviceMatchVO> getMatchDeviceByScreen(@PathVariable(name = "screenCode") String screenCode){
        DeviceMatchVO vo = devicesMatchService.getMatchDeviceByScreenCode(screenCode);
        return ResponseWrap.<DeviceMatchVO>instance().wrap(vo,"成功");
    }

    /**
     * 刷新投屏内容
     * @param deviceId
     * @return
     */
    @PostMapping("/refreshScreen/{deviceId}")
    public ResponseWrap<Void> refreshScreenContent(@PathVariable(name = "deviceId") String deviceId){
        boolean result = devicesMatchService.refreshScreenContent(deviceId);
        if(result){
            return ResponseWrap.<Void>instance().ok();
        }
        return ResponseWrap.<Void>instance().initHttpCode(HttpStatus.NOT_FOUND,"找不到该设备信息");
    }

    /**
     * 解除绑定
     *
     * @param match
     * @return
     */
    @SneakyThrows
    @PostMapping("/unbinding")
    public ResponseWrap<Void> unbinding(@RequestBody DeviceMatchDTO match) {
        boolean result = devicesMatchService.unBindingPair(match.getDeviceId());
        if (result) {
            return ResponseWrap.<Void>instance().ok();
        }
        return ResponseWrap.<Void>instance().initHttpCode(HttpStatus.BAD_REQUEST, "解绑失败");
    }

    @PostMapping("/getResource")
    public ResponseWrap<List<DeviceResource>> getResource(@RequestBody BianJianDeviceResourceDTO dto) {
        return this.devicesMatchService.getResourceList(dto);
    }

    /**
     * 根据渠道和设备类型查询
     */
    @PostMapping("/getDeviceByRegionIdAndType")
    @ApiOperation(value = "根据渠道和设备类型查询")
    public ResponseWrap<List<Device>> getDeviceByRegionIdAndType(@Validated @RequestBody GetDeviceByRegionAndTypeDTO dto) {
        if (null == dto.getRegionId() && CollectionUtils.isEmpty(dto.getDeviceTypeIds())) {
            return ResponseWrap.<List<Device>>instance().initHttpCode(HttpStatus.BAD_REQUEST, "请确认渠道信息和设备类型是否正确！");
        }
        return deviceService.getDeviceByRegionIdAndType(dto.getDeviceTypeIds(), dto.getRegionId());
    }

    /**
     * 获取设备优惠劵，语音包，本地网盘余额，以及国际网盘余额数据
     */
    @GetMapping("/getDeviceResourceByTag/{deviceTag}")
    @ApiOperation(value = "获取设备优惠劵，语音包，本地网盘，以及国际网盘数据")
    public ResponseWrap<DeviceResourceVO> getDeviceResourceByTag(@PathVariable("deviceTag") String deviceTag) {
        return deviceService.getDeviceResourceByTag(deviceTag);
    }


    /**
     * 查询优惠劵信息
     */
    @PostMapping("/getCouponList")
    public ResponseWrap<List<CouponInfo>> getCouponList(@Validated @RequestBody GetCouponListDTO dto) {
        return ResponseWrap.<List<CouponInfo>>instance().ok(deviceService.getCouponList(dto), "查询成功！");
    }

    /**
     * 获取网盘套餐
     *
     * @param dto
     * @return
     */
    @PostMapping("/getSkydriveMeal")
    public ResponseWrap<List<SkydriveMeal>> getSkydriveMeal(@Validated @RequestBody GetSkydriveMealByTypeDTO dto) {
        return remoteSkydriveMealApi.getMealListByTypeAndRegion(dto);
    }

    /**
     * 根据区域id查询语音包套餐列表
     *
     * @param regionId
     * @return
     */
    @GetMapping("/getVoiceMeal/{regionId}")
    public ResponseWrap<List<VoiceMeal>> getVoiceMeal(@PathVariable("regionId") Integer regionId) {
        return remoteVoiceMealApi.getMealListByRegionId(regionId);
    }

    /**
     * 根据区域id查询语音包套餐列表
     *
     * @return
     */
    @GetMapping("/getCloudManagerUser/{deviceTag}")
    public ResponseWrap<CloudManagerMatchUserDTO> getCloudManagerUser(@PathVariable("deviceTag") String deviceTag) throws ValidFailedException {
        return ResponseWrap.<CloudManagerMatchUserDTO>instance().ok(cloudManagerDeviceMatchService.getUserByDeviceTag(deviceTag));
    }

    /**
     * 设备云币账户
     *
     * @return
     */
    @PostMapping("/getDeviceUserWallet")
    public ResponseWrap<PageVo<DeviceUserWalletVO>> getDeviceUserWallet(@RequestBody DeviceUserWalletPageDTO dto) {
        return ResponseWrap.<PageVo<DeviceUserWalletVO>>instance().ok(deviceService.getDeviceUserWallet(dto));
    }

    /**
     * 设备激活列表
     *
     * @param dto
     * @return
     */
    @PostMapping("/getDeviceActivityList")
    public ResponseWrap<PageVo<DeviceActivityVO>> getDeviceActivityList(@RequestBody DeviceUserWalletPageDTO dto) {
        return ResponseWrap.<PageVo<DeviceActivityVO>>instance().ok(deviceService.getDeviceActivityList(dto));
    }


    /**
     * 新版qa远程入库
     *
     * @return
     */
    @PostMapping("/addDeviceByQa")
    public ResponseWrap<Void> addDevice(@RequestBody DeviceAddQaDTO dto) {
        Device device = deviceService.getOne(Wrappers.<Device>lambdaQuery().eq(Device::getTag, dto.getIc()));
        //如果存在了，则直接返回成功
        if (device != null){
            log.info("qa入库设备已经存在，ic:{}, typeCode:{}", dto.getIc(), dto.getDeviceTypeCode());
            return ResponseWrap.<Void>instance().ok();
        }
        deviceService.qaAddDevice(dto);
        return ResponseWrap.<Void>instance().ok();
    }

    /**
     * 获取详细设备信息
     */
    @PostMapping("/getByTag")
    public ResponseWrap<DeviceDetailDTO> getByTag(@Validated @RequestBody GetDeviceByTagDTO dto) {
       return ResponseWrap.<DeviceDetailDTO>instance().ok(deviceService.getDeviceByTag(dto.getDeviceTag()));
    }
}
