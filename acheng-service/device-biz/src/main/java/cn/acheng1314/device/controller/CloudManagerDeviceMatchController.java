package cn.acheng1314.device.controller;

import acheng1314.cn.exceptions.ValidFailedException;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.device.dto.CloudManagerDeviceMatchDTO;
import cn.acheng1314.device.dto.CloudManagerDeviceMatchUpdateDTO;
import cn.acheng1314.device.dto.CloudManagerDeviceQueryDTO;
import cn.acheng1314.device.dto.CloudManagerMatchUserDTO;
import cn.acheng1314.device.entity.CloudManagerDeviceMatch;
import cn.acheng1314.device.service.ICloudManagerDeviceMatchService;
import cn.acheng1314.device.vo.CloudManagerDeviceVO;
import cn.acheng1314.device.vo.DeviceListByRegionVO;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.xml.ws.Response;
import java.util.List;

@RestController
@RequestMapping("cloud/manager/device/match")
public class CloudManagerDeviceMatchController {

    @Autowired
    private ICloudManagerDeviceMatchService cloudManagerDeviceMatchService;

    /**
     * 查询设备信息
     *
     * @param dto
     * @return
     */
    @PostMapping("query")
    public ResponseWrap<List<CloudManagerDeviceVO>> query(@RequestBody CloudManagerDeviceQueryDTO dto) {
        return ResponseWrap.<List<CloudManagerDeviceVO>>instance().ok(cloudManagerDeviceMatchService.queryList(dto));
    }

    /**
     * 更换默认设备
     *
     * @param dto
     * @return
     */
    @PostMapping("changeDefault")
    public ResponseWrap<Void> changeDefault(@RequestBody CloudManagerDeviceMatchDTO dto) {
        cloudManagerDeviceMatchService.changeDefault(dto);
        return ResponseWrap.<Void>instance().ok();
    }

    /**
     * 查询默认设备
     *
     * @param dto
     * @return
     */
    @PostMapping("queryDefault")
    public ResponseWrap<CloudManagerDeviceMatch> queryDefault(@RequestBody CloudManagerDeviceQueryDTO dto) {
        CloudManagerDeviceMatch deviceMatchServiceOne = cloudManagerDeviceMatchService.getOne(Wrappers.<CloudManagerDeviceMatch>lambdaQuery()
                .eq(CloudManagerDeviceMatch::getManagerUserAccount, dto.getUserAccount())
                .eq(CloudManagerDeviceMatch::getDefaultStatus, Boolean.TRUE));
        return ResponseWrap.<CloudManagerDeviceMatch>instance().ok(deviceMatchServiceOne);
    }

    /**
     * 设备绑定
     *
     * @param dto
     * @return
     */
    @PostMapping("matchUser")
    public ResponseWrap<CloudManagerDeviceVO> matchUser(@RequestBody CloudManagerDeviceMatchDTO dto) {
        return ResponseWrap.<CloudManagerDeviceVO>instance().ok(cloudManagerDeviceMatchService.matchUser(dto));
    }

    /**
     * 取消绑定
     *
     * @param dto
     * @return
     */
    @PostMapping("cancelMatchUer")
    public ResponseWrap<Boolean> cancelMatchUser(@RequestBody CloudManagerDeviceMatchDTO dto) throws ValidFailedException {
        return ResponseWrap.<Boolean>instance().ok(cloudManagerDeviceMatchService.cancelMatchUser(dto));
    }

    @PostMapping("updateByUserAccount")
    public ResponseWrap<Void> updateByUserAccount(@RequestBody CloudManagerDeviceMatchUpdateDTO dto) {
        cloudManagerDeviceMatchService.updateByUserAccount(dto);
        return ResponseWrap.<Void>instance().ok();
    }

    @GetMapping("/getByDevice/{deviceTag}")
    public ResponseWrap<CloudManagerMatchUserDTO> getByDevice(@PathVariable("deviceTag")String deviceTag){
        return ResponseWrap.<CloudManagerMatchUserDTO>instance().ok(cloudManagerDeviceMatchService.getUserByDeviceTag(deviceTag));
    }

    @PostMapping("updateDeviceName")
    public ResponseWrap<Void> updateDeviceName(@RequestBody CloudManagerDeviceMatchUpdateDTO dto){
        cloudManagerDeviceMatchService.update(Wrappers.<CloudManagerDeviceMatch>lambdaUpdate()
                .set(CloudManagerDeviceMatch::getDeviceName, dto.getDeviceName())
                .eq(CloudManagerDeviceMatch::getDeviceTag, dto.getDeviceTag()));
        return ResponseWrap.<Void>instance().ok();
    }

    @GetMapping("queryRegionDevice/{userId}")
    public ResponseWrap<List<DeviceListByRegionVO>> queryDeviceByRegion(@PathVariable("userId") String userId){
        return ResponseWrap.<DeviceListByRegionVO>instance().list(cloudManagerDeviceMatchService.queryListByRegion(userId));
    }

}
