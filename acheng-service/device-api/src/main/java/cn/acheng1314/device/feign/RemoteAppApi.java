package cn.acheng1314.device.feign;


import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.device.dto.AddAppUpdateDTO;
import cn.acheng1314.device.dto.DelAppUpdateDTO;
import cn.acheng1314.device.dto.PageAppUpdateDTO;
import cn.acheng1314.device.dto.UpdateAppUpdateDTO;
import cn.acheng1314.device.vo.AppLogVO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * appapi远程调用
 *
 * @author cheng
 */
@FeignClient(contextId = "remoteAppApi", value = "acheng-device")
public interface RemoteAppApi {

    @PostMapping("/app/addUpdate")
    ResponseWrap<Boolean> addUpdate(@Validated @RequestBody AddAppUpdateDTO dto);

    @PostMapping("/app/updateAppLog")
    ResponseWrap<Boolean> updateAppLog(@Validated @RequestBody UpdateAppUpdateDTO dto);

    @PostMapping("/app/delAppLog")
    ResponseWrap<Boolean> delAppLog(@Validated @RequestBody DelAppUpdateDTO dto);

    @PostMapping("/app/page")
    ResponseWrap<PageVo<AppLogVO>> page(@Validated @RequestBody PageAppUpdateDTO dto);

}
