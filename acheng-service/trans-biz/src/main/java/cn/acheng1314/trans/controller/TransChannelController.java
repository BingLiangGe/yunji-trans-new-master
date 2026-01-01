package cn.acheng1314.trans.controller;

import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import acheng1314.cn.util.Assert;
import cn.acheng1314.trans.cache.ChannelASRPreheatTimeCache;
import cn.acheng1314.trans.cache.ChannelCache;
import cn.acheng1314.trans.dto.TransChannelDTO;
import cn.acheng1314.trans.dto.TransChannelPageDTO;
import cn.acheng1314.trans.entity.TransChannel;
import cn.acheng1314.trans.enums.TranslationModeEnum;
import cn.acheng1314.trans.enums.TranslatorNameEnum;
import cn.acheng1314.trans.mapper.TransChannelMapper;
import cn.acheng1314.trans.vo.TransChannelVO;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.stream.Collectors;

/**
 * 翻译通道
 */
@RestController
@RequestMapping("/trans/channel")
public class TransChannelController {
    @Autowired
    private TransChannelMapper transChannelMapper;

    @Autowired
    private ChannelCache channelCache;

    @Autowired
    private ChannelASRPreheatTimeCache channelASRPreheatTimeCache;


    /**
     * 翻译源渠列表
     *
     * @param dto
     * @return
     */
    @PostMapping("page")
    @ResponseBody
    public ResponseWrap<PageVo<TransChannelVO>> listByPage(@Validated @RequestBody TransChannelPageDTO dto) {
        Page<TransChannel> page = new Page<>(dto.getPageNum(), dto.getPageSize());
        IPage<TransChannel> pageList = transChannelMapper.selectPage(page, null);
        //调整返回的数据结构
        IPage<TransChannelVO> aasrAudioFormat = pageList.convert(item -> TransChannelVO.builder()
                .aasrByteOrUrl(item.getAasrByteOrUrl())
                .channelCode(item.getChannelCode())
                .channelName(item.getChannelName())
                .asrPreheatTime(item.getAsrPreheatTime())
                .ttsAudioFormat(item.getTtsAudioFormat())
                .ttsAudioRate(item.getTtsAudioRate())
                .createTime(item.getCreateTime())
                .updateTime(item.getUpdateTime())
                .id(item.getId())
                .aasrAudioFormat(StringUtils.isNotBlank(item.getAasrAudioFormat())
                        ? JSON.parseArray(item.getAasrAudioFormat()).stream().map(Object::toString).collect(Collectors.toList())
                        : new ArrayList<>())
                .build());
        return ResponseWrap.<TransChannelVO>instance().coverToPage(aasrAudioFormat, "获取翻译源渠道分页成功！");
    }

    /**
     * 翻译源渠信息变更
     *
     * @param dto
     * @return
     */
    @PostMapping("update")
    public ResponseWrap<String> update(@Validated @RequestBody TransChannelDTO dto) {
        //查询原始数据
        TransChannel transChannel = transChannelMapper.selectById(dto.getId());

        //校验
        checkChange(dto, transChannel);

        //重构数据库数据
        transChannel = transChannel.toBuilder()
                .updateTime(LocalDateTime.now())
                .ttsAudioFormat(dto.getTtsAudioFormat())
                .asrPreheatTime(dto.getAsrPreheatTime())
                .channelName(dto.getChannelName())
                .ttsAudioRate(dto.getTtsAudioRate())
                .aasrByteOrUrl(dto.getAasrByteOrUrl())
                .aasrAudioFormat(CollectionUtils.isNotEmpty(dto.getAasrAudioFormat()) ? null : JSON.toJSONString(dto.getAasrAudioFormat()))
                .build();
        transChannelMapper.update(transChannel, Wrappers.<TransChannel>lambdaUpdate().eq(TransChannel::getId, dto.getId()));

        //修改缓存
        TranslatorNameEnum translatorName = channelCache.getChannel(transChannel.getId());
        channelCache.updateTransChannel(translatorName, transChannel);
        channelASRPreheatTimeCache.updatePreheatTime(translatorName, TranslationModeEnum.ASR, transChannel.getAsrPreheatTime());
        return ResponseWrap.<String>instance().ok(null, "成功");
    }

    /**
     * 检查变更
     *
     * @param dto          传入参数
     * @param transChannel 原始数据
     * @return
     */
    private void checkChange(TransChannelDTO dto, TransChannel transChannel) {
        Assert.isNull(transChannel, "传入id不正确");
        //异步转写参数配置值修改校验
        Assert.check(StringUtils.isBlank(transChannel.getAasrAudioFormat()) && CollectionUtils.isNotEmpty(dto.getAasrAudioFormat()), "该翻译通道暂无aasr（异步转写）功能。无法配置支持文件类型");
        Assert.check(StringUtils.isBlank(transChannel.getAasrByteOrUrl()) && StringUtils.isNotBlank(dto.getAasrByteOrUrl()), "该翻译通道暂无aasr（异步转写）功能。无法配置创建任务请求方式");
        Assert.check(transChannel.getAsrPreheatTime() != -1 && transChannel.getAsrPreheatTime() <= 0, "asr预热过期时间必须是【-1】代表无ASR功能，或者是1-60");
        //如果tts返回音频格式有变更
        if (!StringUtils.equals(transChannel.getTtsAudioFormat(), dto.getTtsAudioFormat())) {
            Assert.isNull(transChannel.getTtsAudioFormat(), "该服务源的不具备TTS服务，无法设置TTS返回音频流的格式");
            Assert.isNull(dto.getTtsAudioFormat(), "该服务源TTS返回音频流的格式不能为空");
        }
        //如果时间有变更，则参与以下校验
        if (!transChannel.getAsrPreheatTime().equals(dto.getAsrPreheatTime())) {
            Assert.check(-1 == transChannel.getAsrPreheatTime(), "该翻译渠道的不具备ASR服务，无法设置ASR服务预热过期时间");
            Assert.check(dto.getAsrPreheatTime() < 1 || dto.getAsrPreheatTime() > 60, "预热过期时间必须在1 -> 60（包含1与60）之间");
        }
    }
}
