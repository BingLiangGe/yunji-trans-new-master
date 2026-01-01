package cn.acheng1314.device.feign;

import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.device.entity.AppPhoneLog;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(contextId = "remoteAppPhoneLogApi", value = "acheng-device")
public interface RemoteAppPhoneLogApi {

    @GetMapping("/app/phone/log/getAppVersion/{terminalType}")
    ResponseWrap<AppPhoneLog> getAppVersion(@PathVariable("terminalType") String terminalType);
}
