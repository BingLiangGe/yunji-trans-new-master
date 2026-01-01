package cn.acheng1314.trans.feign;

import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.trans.dto.TransChannelDTO;
import cn.acheng1314.trans.dto.TransChannelPageDTO;
import cn.acheng1314.trans.vo.TransChannelVO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseBody;

/**
 * 翻译渠道服务
 */
@FeignClient(contextId = "remoteTransChannelService", value = "acheng-trans")
public interface RemoteTransChannelApi {

    @PostMapping("/trans/channel/update")
    @ResponseBody
    ResponseWrap<String> update(@Validated @RequestBody TransChannelDTO dto);

    @PostMapping("/trans/channel/page")
    @ResponseBody
    ResponseWrap<PageVo<TransChannelVO>> listByPage(@Validated @RequestBody TransChannelPageDTO dto);

}
