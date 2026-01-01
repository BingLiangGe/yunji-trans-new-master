package cn.acheng1314.trans.feign;

import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.trans.dto.TransWeightChangeDTO;
import cn.acheng1314.trans.dto.TransWeightPageDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseBody;

/**
 * 权重服务
 */
@FeignClient(contextId = "remoteTransWeightApi", value = "acheng-trans")
public interface RemoteTransWeightApi {

    @PostMapping("trans/weight/list")
    @ResponseBody
    ResponseWrap list(@RequestBody TransWeightPageDTO dto);

    @PostMapping("trans/weight/change")
    @ResponseBody
    ResponseWrap change(@RequestBody TransWeightChangeDTO dto);
}
