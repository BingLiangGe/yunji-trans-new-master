package cn.acheng1314.trans.feign;

import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.trans.enums.TranslationModeEnum;
import cn.acheng1314.trans.vo.TransChannelsVO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.List;

/**
 * 翻译服务名列表与与翻译者列表
 */
@FeignClient(contextId = "remoteTranslationBasicsService", value = "acheng-trans")
public interface RemoteTranslationBasicsApi {

    @PostMapping("/trans/translationMode")
    @ResponseBody
    ResponseWrap<List<TranslationModeEnum>> translationMode();

    @PostMapping("/trans/asyncTransferCreateTaskRequestMethods")
    @ResponseBody
    ResponseWrap asyncTransferCreateTaskRequestMethods();

    @PostMapping("/trans/channels")
    @ResponseBody
    ResponseWrap<List<TransChannelsVO>> channels();

    @PostMapping("/trans/audioFormats")
    @ResponseBody
    ResponseWrap<List<String>> audioFormats();

    @PostMapping("/trans/audioRates")
    @ResponseBody
    ResponseWrap<List<Integer>> audioRates();
}
