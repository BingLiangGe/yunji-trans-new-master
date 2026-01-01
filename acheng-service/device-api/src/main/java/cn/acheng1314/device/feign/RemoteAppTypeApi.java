package cn.acheng1314.device.feign;

import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.device.dto.AddAppTypeDTO;
import cn.acheng1314.device.dto.DelAppTypeDTO;
import cn.acheng1314.device.dto.PageAppTypeDTO;
import cn.acheng1314.device.dto.UpdateAppTypeDTO;
import cn.acheng1314.device.vo.AppTypeVO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;


/**
 * app类型远程服务
 *
 * @author cheng
 */
@FeignClient(contextId = "remoteAppTypeApi", value = "acheng-device")
public interface RemoteAppTypeApi {

    @PostMapping("/appType/add")
    ResponseWrap<Boolean> add(@Validated @RequestBody AddAppTypeDTO dto);

    @PostMapping("/appType/update")
    ResponseWrap<Boolean> update(@Validated @RequestBody UpdateAppTypeDTO dto);

    @PostMapping("/appType/page")
    ResponseWrap<PageVo<AppTypeVO>> page(@Validated @RequestBody PageAppTypeDTO dto);

    @PostMapping("/appType/del")
    ResponseWrap<Boolean> del(@Validated @RequestBody DelAppTypeDTO dto);
}
