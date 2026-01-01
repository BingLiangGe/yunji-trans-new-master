package cn.acheng1314.trans.feign;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

/**
 * @author snh
 * @description: TODO
 * @date 2022/3/31
 */
@FeignClient(contextId = "remoteRefreshScreenService", value = "acheng-trans")
public interface RemoteRefreshScreenApi {


    @PostMapping("/screen/refresh/{masterDevice}")
    boolean refreshScreen(@PathVariable(name = "masterDevice") String masterDevice);

    @PostMapping("/screen/refreshContent/{masterDevice}")
    boolean refreshContent(@PathVariable(name = "masterDevice") String masterDevice);

}
