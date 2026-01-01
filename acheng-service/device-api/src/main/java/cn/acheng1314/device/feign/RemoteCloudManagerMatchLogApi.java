package cn.acheng1314.device.feign;

import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.device.dto.CloudManagerMatchLogAddDTO;
import cn.acheng1314.device.dto.CloudManagerMatchLogPageDTO;
import cn.acheng1314.device.vo.CloudManagerMatchLogPageVO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(contextId = "remoteCloudManagerMatchLogApi", value = "acheng-device")
public interface RemoteCloudManagerMatchLogApi {

    @PostMapping("cloud/manager/match/log/saveLog")
    ResponseWrap<Void> saveLog(@RequestBody CloudManagerMatchLogAddDTO dto);

    @PostMapping("cloud/manager/match/log/getPage")
    ResponseWrap<PageVo<CloudManagerMatchLogPageVO>> getPage(@RequestBody CloudManagerMatchLogPageDTO dto);
}
