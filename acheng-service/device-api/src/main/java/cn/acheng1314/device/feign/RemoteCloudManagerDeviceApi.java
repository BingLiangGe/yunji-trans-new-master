package cn.acheng1314.device.feign;

import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.device.dto.CloudManagerDeviceMatchDTO;
import cn.acheng1314.device.dto.CloudManagerDeviceMatchUpdateDTO;
import cn.acheng1314.device.dto.CloudManagerDeviceQueryDTO;
import cn.acheng1314.device.dto.CloudManagerMatchUserDTO;
import cn.acheng1314.device.entity.CloudManagerDeviceMatch;
import cn.acheng1314.device.vo.CloudManagerDeviceVO;
import cn.acheng1314.device.vo.DeviceListByRegionVO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

@FeignClient(contextId = "remoteCloudManagerDeviceApi", value = "acheng-device")
public interface RemoteCloudManagerDeviceApi {

    @PostMapping("cloud/manager/device/match/matchUser")
    ResponseWrap<CloudManagerDeviceVO> matchUser(@RequestBody CloudManagerDeviceMatchDTO dto);

    @PostMapping("cloud/manager/device/match/cancelMatchUer")
    ResponseWrap<Boolean> cancelMatchUser(@RequestBody CloudManagerDeviceMatchDTO dto);

    @PostMapping("cloud/manager/device/match/query")
    ResponseWrap<List<CloudManagerDeviceVO>> query(@RequestBody CloudManagerDeviceQueryDTO dto);

    @PostMapping("cloud/manager/device/match/changeDefault")
    ResponseWrap<Void> changeDefault(@RequestBody CloudManagerDeviceMatchDTO dto);

    @PostMapping("cloud/manager/device/match/queryDefault")
    ResponseWrap<CloudManagerDeviceMatch> queryDefault(@RequestBody CloudManagerDeviceQueryDTO dto);

    @PostMapping("cloud/manager/device/match/updateByUserAccount")
    ResponseWrap<Void> updateByUserAccount(@RequestBody CloudManagerDeviceMatchUpdateDTO dto);

    @GetMapping("cloud/manager/device/match/getByDevice/{deviceTag}")
    ResponseWrap<CloudManagerMatchUserDTO> getByDevice(@PathVariable("deviceTag")String deviceTag);

    @PostMapping("cloud/manager/device/match/updateDeviceName")
    ResponseWrap<Void> updateDeviceName(@RequestBody CloudManagerDeviceMatchUpdateDTO dto);

    @GetMapping("cloud/manager/device/match/queryRegionDevice/{userId}")
    ResponseWrap<List<DeviceListByRegionVO>> queryDeviceByRegion(@PathVariable("userId") String userId);
}
