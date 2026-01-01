package cn.acheng1314.trans.feign;

import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.trans.entity.TransSystemCode;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;


@FeignClient(contextId = "remoteTransSystemCodeApi", value = "acheng-trans")
public interface RemoteTransSystemCodeApi {

    @GetMapping("trans/system/code/getByCode/{sysCode}")
    ResponseWrap<TransSystemCode> getByCode(@PathVariable("sysCode") String sysCode);

}
