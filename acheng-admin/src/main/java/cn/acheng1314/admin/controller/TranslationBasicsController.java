package cn.acheng1314.admin.controller;

import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.trans.enums.TranslationModeEnum;
import cn.acheng1314.trans.feign.RemoteTranslationBasicsApi;
import cn.acheng1314.trans.vo.TransChannelsVO;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @Title:
 * @Author: X-TAN
 * @Date: 2020/4/16 16:01
 */
@AllArgsConstructor
@RestController
@RequestMapping("trans")
public class TranslationBasicsController {

    private final RemoteTranslationBasicsApi remoteTranslationBasicsApi;

    /**
     * 查询翻译服务
     *
     * @return
     */
    @PostMapping("translationMode")
    public ResponseWrap<List<TranslationModeEnum>> translationMode() {
        return remoteTranslationBasicsApi.translationMode();
    }

    /**
     * 查询服务源
     */
    @PostMapping("channels")
    public ResponseWrap<List<TransChannelsVO>> channels() {
        return remoteTranslationBasicsApi.channels();
    }

    /**
     * 查询TTS返回音频流格式
     *
     * @return
     */
    @PostMapping("audioFormats")
    public ResponseWrap<List<String>> audioFormats() {
        return remoteTranslationBasicsApi.audioFormats();
    }

    /**
     * 查询TTS返回音频流采样率
     *
     * @return
     */
    @PostMapping("audioRates")
    public ResponseWrap<List<Integer>> audioRates() {
        return remoteTranslationBasicsApi.audioRates();
    }
}
