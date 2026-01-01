package cn.acheng1314.trans.feign;

import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.trans.dto.*;
import cn.acheng1314.trans.vo.TransChannelsVO;
import cn.acheng1314.trans.vo.TransTtWordsInvokeDetailVO;
import cn.acheng1314.trans.vo.TransTtWordsPageVO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.List;

/**
 * 翻译服务名列表与与翻译者列表
 */
@FeignClient(contextId = "remoteTransTtWordsApi", value = "acheng-trans")
public interface RemoteTransTtWordsApi {

    @PostMapping("/trans/ttWords/put")
    @ResponseBody
    ResponseWrap<Boolean> put(@RequestBody @Validated TransTtWordsPutDTO dto);

    @PostMapping("/trans/ttWords/del")
    @ResponseBody
    ResponseWrap<Boolean> del(@RequestBody @Validated TransTtWordsDelDTO dto);

    @PostMapping("/trans/ttWords/page")
    @ResponseBody
    ResponseWrap<PageVo<TransTtWordsPageVO>> page(@RequestBody @Validated TransTtWordsPageDTO dto);

    @PostMapping("/trans/ttWords/wordInvokeDetail")
    @ResponseBody
    ResponseWrap<List<TransTtWordsInvokeDetailVO>> wordInvokeDetail(@RequestBody @Validated TransTtWordsInvokeDetailDTO dto);

    @PostMapping("/trans/ttWords/supportChannels")
    @ResponseBody
    ResponseWrap<List<TransChannelsVO>> supportChannels(@RequestBody @Validated TransTtWordsSupportChannelsDTO dto);
}
