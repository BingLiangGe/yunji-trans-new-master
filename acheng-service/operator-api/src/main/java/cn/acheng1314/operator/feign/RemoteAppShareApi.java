package cn.acheng1314.operator.feign;

import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.device.dto.AppShareDTO;
import cn.acheng1314.device.vo.DeviceCloudFileVO;
import cn.acheng1314.operator.entity.AppShare;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

@FeignClient(contextId = "remoteAppShareApi", value = "acheng-operator")
public interface RemoteAppShareApi {

    @PostMapping("/app/share/createShare")
    ResponseWrap<AppShare> createShare(@RequestBody AppShareDTO dto);

    @GetMapping("/app/share/getDate/{shareId}")
    ResponseWrap<List<DeviceCloudFileVO>> getDate(@PathVariable("shareId") String shareId);
}
