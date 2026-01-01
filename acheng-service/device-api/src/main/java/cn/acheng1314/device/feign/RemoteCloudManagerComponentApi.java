package cn.acheng1314.device.feign;

import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.device.dto.CloudManagerComponentQueryDTO;
import cn.acheng1314.device.dto.DeviceServeOrAbilityPageDTO;
import cn.acheng1314.device.dto.DeviceServicePageDTO;
import cn.acheng1314.device.entity.CloudManagerComponent;
import cn.acheng1314.device.entity.DeviceAbility;
import cn.acheng1314.device.entity.DeviceServe;
import cn.acheng1314.device.vo.CloudManagerComponentServiceVO;
import cn.acheng1314.device.vo.CloudManagerComponentVO;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

@FeignClient(contextId = "remoteCloudManagerComponentApi", value = "acheng-device")
public interface RemoteCloudManagerComponentApi {

    @PostMapping("cloud/manager/component/list")
    ResponseWrap<List<CloudManagerComponentVO>> list(@RequestBody CloudManagerComponentQueryDTO dto);

    @PostMapping("cloud/manager/component/getPage")
    ResponseWrap<Page<CloudManagerComponentServiceVO>> getPage(@RequestBody DeviceServicePageDTO dto);

    @PostMapping("cloud/manager/component/addInfo")
    ResponseWrap<Void> addInfo(@RequestBody CloudManagerComponent cloudManagerComponent);

    @PostMapping("cloud/manager/component/getDeviceServePage")
    ResponseWrap<IPage<DeviceServe>> getDeviceServePage(@RequestBody DeviceServeOrAbilityPageDTO dto);

    @PostMapping("cloud/manager/component/getAbilityPage")
    ResponseWrap<IPage<DeviceAbility>> getAbilityPage(@RequestBody DeviceServeOrAbilityPageDTO dto);

    @PostMapping("cloud/manager/component/getByRoutTag")
    ResponseWrap<List<CloudManagerComponent>> getByRoutTag(@RequestBody List<String> routTags);

    @GetMapping("cloud/manager/device/getAll/{deviceTag}")
    ResponseWrap<CloudManagerComponentVO> getAll(@PathVariable("deviceTag") String deviceTag);

}
