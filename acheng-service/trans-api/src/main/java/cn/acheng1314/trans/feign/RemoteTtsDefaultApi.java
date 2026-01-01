package cn.acheng1314.trans.feign;

import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.trans.dto.DelTTSDefaultDTO;
import cn.acheng1314.trans.dto.TransTtsDefaultDTO;
import cn.acheng1314.trans.dto.TtsDefaultPageDTO;
import cn.acheng1314.trans.enums.TranslationModeEnum;
import cn.acheng1314.trans.vo.TransChannelsVO;
import cn.acheng1314.trans.vo.TransTtsDefaultVO;
import com.alibaba.fastjson.JSONObject;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.List;
import java.util.Map;

@FeignClient(contextId = "remoteTtsDefaultService", value = "acheng-trans")
public interface RemoteTtsDefaultApi {

    @PostMapping("/trans/tts/default/add")
    @ResponseBody
    ResponseWrap<Void> add(@Validated @RequestBody TransTtsDefaultDTO dto);

    @PostMapping("/trans/tts/default/update")
    @ResponseBody
    ResponseWrap<Void> update(@Validated @RequestBody TransTtsDefaultDTO dto);

    @PostMapping("/trans/tts/default/del")
    @ResponseBody
    ResponseWrap<Void> del(@Validated @RequestBody DelTTSDefaultDTO dto);

    @PostMapping("/trans/tts/default/page")
    @ResponseBody
    ResponseWrap<PageVo<TransTtsDefaultVO>> page(@Validated @RequestBody TtsDefaultPageDTO dto);

    @PostMapping("/trans/tts/default/changeEnabled")
    @ResponseBody
    ResponseWrap<Boolean> changeEnabled(@RequestBody JSONObject jsonObject);

    @PostMapping("/trans/tts/default/enabled")
    @ResponseBody
    ResponseWrap<Boolean> enabled();

    @PostMapping("/trans/tts/default/langChannelsSupport")
    @ResponseBody
    ResponseWrap<Map<TranslationModeEnum, List<TransChannelsVO>>> langChannelsSupport(@RequestBody JSONObject jsonObject);
}
