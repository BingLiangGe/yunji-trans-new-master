package cn.acheng1314.multimedia.feign;

import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.multimedia.dto.DeviceResourceDTO;
import cn.acheng1314.multimedia.model.DeviceResource;
import cn.acheng1314.multimedia.tag.Add;
import cn.acheng1314.multimedia.tag.Delete;
import cn.acheng1314.multimedia.tag.Query;
import cn.acheng1314.multimedia.tag.Update;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

/**
 * 设备资源远程调用
 */
@FeignClient(contextId = "remoteDeviceResourceApi", value = "acheng-multimedia")
public interface RemoteDeviceResourceApi {

    @PostMapping("/device/resource/page")
    ResponseWrap<PageVo<DeviceResource>> page(@Validated(Query.class) @RequestBody DeviceResourceDTO dto);

    @PostMapping("/device/resource/add")
    ResponseWrap<Void> add(@Validated(Add.class) @RequestBody DeviceResourceDTO dto);

    @PostMapping("/device/resource/update")
    ResponseWrap<Void> update(@Validated(Update.class) @RequestBody DeviceResourceDTO dto);

    @PostMapping("/device/resource/del")
    ResponseWrap<Void> del(@Validated(Delete.class) @RequestBody DeviceResourceDTO dto);


    @PostMapping("/device/resource/list")
    ResponseWrap<List<DeviceResource>> list(@RequestBody DeviceResourceDTO dto);
}
