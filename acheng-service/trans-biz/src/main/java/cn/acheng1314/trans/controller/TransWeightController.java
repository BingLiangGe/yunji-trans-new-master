package cn.acheng1314.trans.controller;

import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.trans.cache.ChannelWeightCache;
import cn.acheng1314.trans.dto.TransWeightChangeDTO;
import cn.acheng1314.trans.dto.TransWeightPageDTO;
import cn.acheng1314.trans.entity.TransChannel;
import cn.acheng1314.trans.entity.TransWeight;
import cn.acheng1314.trans.mapper.TransChannelMapper;
import cn.acheng1314.trans.mapper.TransWeightMapper;
import cn.acheng1314.trans.enums.TranslationModeEnum;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @Title: 权重后台调节接口
 * @Author: X-TAN
 * @Date: 2020/5/7 19:50
 */
@RestController
@RequestMapping("trans/weight")
public class TransWeightController {

    @Autowired
    private TransWeightMapper transWeightMapper;

    @Autowired
    private TransChannelMapper transChannelMapper;

    @Autowired
    private ChannelWeightCache channelWeightCache;

    @PostMapping("list")
    public ResponseWrap<IPage<JSONObject>> list(@RequestBody TransWeightPageDTO dto) {
        /**
         * 如果服务名为空，赋予默认值
         */
        if (StringUtils.isBlank(dto.getTransType())) {
            dto.setTransType(TranslationModeEnum.ASR.name());
        }

        IPage<TransWeight> transWeightModelIPage = transWeightMapper.selectPage(new Page<>(dto.getPageNum(), dto.getPageSize()),
                Wrappers.<TransWeight>lambdaQuery()
                        .eq(StringUtils.isNotBlank(dto.getTransType()), TransWeight::getTransType, dto.getTransType())
                        .orderByAsc(TransWeight::getWeight));

        List<JSONObject> collect = transWeightModelIPage.getRecords().stream().map(item -> JSON.parseObject(JSON.toJSONString(item))).collect(Collectors.toList());
        List<TransChannel> transChannelsModels = transChannelMapper.selectList(null);
        collect.forEach(item -> {
                    TransChannel transChannel = transChannelsModels.stream()
                            .filter(channel -> channel.getId().equals(item.getInteger("channelId")))
                            .findFirst()
                            .get();
                    item.put("channelName", transChannel.getChannelName());
                    String updateTime = item.getString("updateTime");
                    item.put("updateTime", StringUtils.isNotBlank(updateTime) ? updateTime : null);
                }
        );

        IPage<JSONObject> result = new Page<>();
        result.setRecords(collect);
        result.setTotal(transWeightModelIPage.getTotal());
        result.setSize(transWeightModelIPage.getSize());
        result.setCurrent(transWeightModelIPage.getCurrent());
        result.setPages(transWeightModelIPage.getPages());
        return ResponseWrap.<IPage<JSONObject>>instance().ok(result, "成功");
    }

    /**
     * 权重变更
     *
     * @param dto
     * @return
     */
    @PostMapping("change")
    public ResponseWrap<String> change(@RequestBody TransWeightChangeDTO dto) {
        TranslationModeEnum mode = TranslationModeEnum.getTranslationMode(dto.getTransType());
        if (!channelWeightCache.updateCheck(mode, dto.getWeights())) {
            return ResponseWrap.<String>instance().notFound("列表非法");
        }

        /**
         * 如果有必要的话可以设定一个时间锁禁止频繁变更
         * 因为该表只是一个依照参考，非是在项目运行中的主要数据来源存在，可以执行逐条批量更改
         */
        dto.getWeights().forEach(item -> transWeightMapper.update(TransWeight.builder()
                        .weight(item.getWeight())
                        .updateTime(LocalDateTime.now())
                        .build()
                , Wrappers.<TransWeight>lambdaUpdate()
                        .eq(TransWeight::getTransType, dto.getTransType())
                        .eq(TransWeight::getChannelId, item.getChannelId()))
        );

        channelWeightCache.updateScore(mode, dto.getWeights());
        return ResponseWrap.<String>instance().ok(null, "成功");
    }
}
