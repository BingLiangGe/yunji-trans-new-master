package cn.acheng1314.trans.feign;

import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.trans.dto.AsrListReqDTO;
import cn.acheng1314.trans.dto.AsrReqDTO;
import cn.acheng1314.trans.dto.TtReqDTO;
import cn.acheng1314.trans.dto.TtsReqDTO;
import cn.acheng1314.trans.vo.AllSupportLangVO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.MediaType;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.List;

/**
 * 翻译服务
 */
@FeignClient(contextId = "remoteTransService", value = "acheng-trans")
public interface RemoteTransApi {
    /**
     * 文本翻译接口
     *
     * @param dto
     * @return
     */
    @PostMapping("/trans/textTrans")
    @ResponseBody
    ResponseWrap<String> translate(@Validated @RequestBody TtReqDTO dto);

    /**
     * TTS合成接口
     *
     * @param dto
     * @return
     */
    @PostMapping("/trans/getTTS")
    @ResponseBody
    ResponseWrap<byte[]> tts(@Validated @RequestBody TtsReqDTO dto);

    /**
     * ASR语音识别
     *
     * @param dto
     * @return
     */
    @PostMapping("/trans/speechToText")
    @ResponseBody
    ResponseWrap<String> asr(@Validated @RequestBody AsrReqDTO dto);

    /**
     * 压缩传输asr
     */
    @ResponseBody
    @PostMapping(value = "/trans/asrdecode", produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    ResponseWrap<String> asrDecode(@Validated @RequestBody AsrListReqDTO dto);

    /**
     * 压缩传输tts
     *
     * @param dto
     * @return
     */
    @ResponseBody
    @PostMapping(value = "/trans/ttsencode")
    ResponseWrap<List<byte[]>> ttsEncode(@Validated @RequestBody TtsReqDTO dto);

    /**
     * 获取网优所支持的语言
     * @return
     */
    @GetMapping("/trans/getWangYouSupport")
    ResponseWrap<List<AllSupportLangVO>> getWangYouSupport();
}
