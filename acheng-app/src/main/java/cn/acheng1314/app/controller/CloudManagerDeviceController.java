package cn.acheng1314.app.controller;

import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.app.security.core.pojo.UserPrincipal;
import cn.acheng1314.app.vo.ComponentAllVO;
import cn.acheng1314.device.dto.*;
import cn.acheng1314.device.entity.CloudManagerDeviceMatch;
import cn.acheng1314.device.feign.RemoteCloudManagerComponentApi;
import cn.acheng1314.device.feign.RemoteCloudManagerDeviceApi;
import cn.acheng1314.device.feign.RemoteDeviceApi;
import cn.acheng1314.device.feign.RemoteDeviceSystemInfoApi;
import cn.acheng1314.device.vo.*;
import cn.acheng1314.operator.dto.GetSkydriveMealByTypeDTO;
import cn.acheng1314.operator.entity.SkydriveMeal;
import cn.acheng1314.operator.entity.VoiceMeal;
import cn.acheng1314.operator.feign.RemoteSkydriveMealApi;
import cn.acheng1314.operator.feign.RemoteVoiceMealApi;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("cloud/manager/device")
public class CloudManagerDeviceController {

    @Autowired
    private RemoteCloudManagerDeviceApi remoteCloudManagerDeviceApi;

    @Autowired
    private RemoteVoiceMealApi remoteVoiceMealApi;

    @Autowired
    private RemoteDeviceApi remoteDeviceApi;

    @Autowired
    private RemoteSkydriveMealApi remoteSkydriveMealApi;

    @Autowired
    private RemoteDeviceSystemInfoApi remoteDeviceSystemInfoApi;

    @Autowired
    private RemoteCloudManagerComponentApi remoteCloudManagerComponentApi;

    @PostMapping("query")
    public ResponseWrap<List<CloudManagerDeviceVO>> query(@AuthenticationPrincipal UserPrincipal userPrincipal) {
        CloudManagerDeviceQueryDTO cloudManagerDeviceQueryDTO = new CloudManagerDeviceQueryDTO();
        cloudManagerDeviceQueryDTO.setUserAccount(userPrincipal.getMobile());
        return remoteCloudManagerDeviceApi.query(cloudManagerDeviceQueryDTO);
    }

    @PostMapping("changeDefault")
    ResponseWrap<Void> changeDefault(@RequestBody CloudManagerDeviceMatchDTO dto, @AuthenticationPrincipal UserPrincipal userPrincipal) {
        dto.setUserAccount(userPrincipal.getMobile());
        return remoteCloudManagerDeviceApi.changeDefault(dto);
    }

    @PostMapping("queryDefault")
    ResponseWrap<CloudManagerDeviceMatch> queryDefault(@AuthenticationPrincipal UserPrincipal userPrincipal) {
        CloudManagerDeviceQueryDTO dto = new CloudManagerDeviceQueryDTO();
        dto.setUserAccount(userPrincipal.getMobile());
        return remoteCloudManagerDeviceApi.queryDefault(dto);
    }

    /**
     * 绑定设备
     *
     * @param dto
     * @return
     */
    @PostMapping("matchUser")
    public ResponseWrap<CloudManagerDeviceVO> matchUser(@RequestBody CloudManagerDeviceMatchDTO dto, @AuthenticationPrincipal UserPrincipal userPrincipal) {
        dto.setUserAccount(userPrincipal.getMobile());
        return remoteCloudManagerDeviceApi.matchUser(dto);
    }

    /**
     * 解绑设备
     *
     * @param dto
     * @return
     */
    @PostMapping("cancelMatchUser")
    public ResponseWrap<Boolean> cancelMatchUser(@RequestBody CloudManagerDeviceMatchDTO dto, @AuthenticationPrincipal UserPrincipal userPrincipal) {
        dto.setUserAccount(userPrincipal.getMobile());
        return remoteCloudManagerDeviceApi.cancelMatchUser(dto);
    }

    /**
     * 获取设备优惠劵，语音包，本地网盘余额，以及国际网盘余额数据
     */
    @GetMapping("/getDeviceResourceByTag/{deviceTag}")
    @ApiOperation(value = "获取设备优惠劵，语音包，本地网盘，以及国际网盘数据")
    public ResponseWrap<DeviceResourceVO> getDeviceResourceByTag(@PathVariable("deviceTag") String deviceTag) {
        return remoteDeviceApi.getDeviceResourceByTag(deviceTag);
    }


    /**
     * 查询优惠劵信息
     */
    @PostMapping("/getCouponList")
    public ResponseWrap<List<CouponInfo>> getCouponList(@Validated @RequestBody GetCouponListDTO dto) {
        return remoteDeviceApi.getCouponList(dto);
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
     * 获取设备系统信息
     *
     * @param dto
     * @return
     */
    @PostMapping("/getSysInfo")
    public ResponseWrap<DeviceSystemInfoQueryVO> getSysInfoByTag(@RequestBody DeviceSystemInfoDTO dto) {
        return remoteDeviceSystemInfoApi.getByDeviceTag(dto);
    }

    /**
     * 修改设备别名
     *
     * @param dto
     * @return
     */
    @PostMapping("/updateDeviceName")
    public ResponseWrap<Void> updateDeviceName(@RequestBody CloudManagerDeviceMatchUpdateDTO dto) {
        return remoteCloudManagerDeviceApi.updateDeviceName(dto);
    }

    @GetMapping("/getAll")
    public ResponseWrap<CloudManagerComponentVO> getAll(@RequestBody ComponentAllVO componentAllVO) {
        return remoteCloudManagerComponentApi.getAll(componentAllVO.getDeviceTag());
    }

    @GetMapping("/queryRegionDevice")
    ResponseWrap<List<DeviceListByRegionVO>> queryDeviceByRegion(@AuthenticationPrincipal UserPrincipal userPrincipal) {
        return remoteCloudManagerDeviceApi.queryDeviceByRegion(userPrincipal.getUserId());
    }
}
