package cn.acheng1314.trans.feign;


import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.trans.entity.TransVipLevel;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;

import java.util.List;

@FeignClient(contextId = "remoteTransVipLevelApi", value = "acheng-trans")
public interface RemoteTransVipLevelApi {

    @PostMapping("trans/vip/level/list")
    ResponseWrap<List<TransVipLevel>> list();
}
