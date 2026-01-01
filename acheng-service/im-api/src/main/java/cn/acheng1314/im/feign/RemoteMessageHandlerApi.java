package cn.acheng1314.im.feign;

import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.im.dto.ImMessageInfoDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseBody;

/**
 * im消息处理服务
 */
@FeignClient(contextId = "remoteMessageHandlerApi", value = "acheng-im")
public interface RemoteMessageHandlerApi {

    @PostMapping("/message/handler")
    @ResponseBody
    public ResponseWrap<Void> handler(@RequestBody @Validated ImMessageInfoDTO dto);

}
