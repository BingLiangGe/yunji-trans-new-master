package cn.acheng1314.trans.feign;

import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.trans.dto.TransWSRelatedOnlineDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(contextId = "remoteTransWSRelatedApi", value = "acheng-trans")
public interface RemoteTransWSRelatedApi {

    @PostMapping("trans/ws/related/checkOnline")
    ResponseWrap<Boolean> checkOnline(@RequestBody TransWSRelatedOnlineDTO transWSRelatedOnlineDTO);
}
