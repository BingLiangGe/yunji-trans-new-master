package cn.acheng1314.im.feign;

import acheng1314.cn.model.ResponseWrap;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * im用户上下线服务
 */
@FeignClient(contextId = "remoteUserOnlineApi", value = "acheng-im")
public interface RemoteUserOnlineApi {

    @GetMapping("/userOnline/online/{userId}/{clientType}")
    @ResponseBody
    ResponseWrap online(@PathVariable("userId") String userId, @PathVariable("clientType") String clientType);

    @GetMapping("/userOnline/offline/{userId}/{clientType}")
    @ResponseBody
    ResponseWrap offline(@PathVariable("userId") String userId, @PathVariable("clientType") String clientType);

}
