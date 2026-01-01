package cn.acheng1314.trans.controller;

import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.trans.entity.TransChannel;
import cn.acheng1314.trans.mapper.TransChannelMapper;
import acheng1314.cn.enums.AudioFormatEnum;
import acheng1314.cn.enums.AudioRateEnum;
import cn.acheng1314.trans.enums.TranslationModeEnum;
import cn.acheng1314.trans.vo.TransChannelsVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * @Title:
 * @Author: X-TAN
 * @Date: 2020/4/16 16:01
 */
@RestController
@RequestMapping("trans")
public class TranslationBasicsController {

    @Autowired
    private TransChannelMapper transChannelMapper;

    /**
     * 查询翻译服务
     *
     * @return
     */
    @PostMapping("translationMode")
    public ResponseWrap<List<TranslationModeEnum>> translationMode() {
        List<TranslationModeEnum> collect = Stream.of(TranslationModeEnum.values()).collect(Collectors.toList());
        return ResponseWrap.<List<TranslationModeEnum>>instance().wrap(collect, "成功");
    }

    /**
     * 查询TTS返回音频流格式
     *
     * @return
     */
    @PostMapping("audioFormats")
    public ResponseWrap<List<String>> audioFormats() {
        List<String> collect = Stream.of(AudioFormatEnum.values()).map(AudioFormatEnum::getValue).collect(Collectors.toList());
        return ResponseWrap.<List<String>>instance().wrap(collect, "成功");
    }

    /**
     * W
     * 查询TTS返回音频流采样率
     *
     * @return
     */
    @PostMapping("audioRates")
    public ResponseWrap<List<Integer>> audioRates() {
        List<Integer> collect = Stream.of(AudioRateEnum.values()).map(AudioRateEnum::getRate).collect(Collectors.toList());
        return ResponseWrap.<List<Integer>>instance().wrap(collect, "成功");
    }

    /**
     * 查询翻译通道
     */
    @PostMapping("channels")
    public ResponseWrap<List<TransChannelsVO>> channels() {
        List<TransChannelsVO> objects = new ArrayList<>();
        List<TransChannel> transChannelsModels = transChannelMapper.selectList(null);
        transChannelsModels.forEach(item -> objects.add(TransChannelsVO.convert(item)));
        return ResponseWrap.<List<TransChannelsVO>>instance().wrap(objects, "成功");
    }
}
