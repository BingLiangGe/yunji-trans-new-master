package cn.acheng1314.trans.controller;

import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import acheng1314.cn.util.Assert;
import cn.acheng1314.trans.cache.ChannelCache;
import cn.acheng1314.trans.cache.ChannelsLanguageCache;
import cn.acheng1314.trans.dto.*;
import cn.acheng1314.trans.entity.TransTtChannelWords;
import cn.acheng1314.trans.entity.TransTtWords;
import cn.acheng1314.trans.enums.TranslationModeEnum;
import cn.acheng1314.trans.enums.TranslatorNameEnum;
import cn.acheng1314.trans.mapper.TransChannelMapper;
import cn.acheng1314.trans.service.ITransLangService;
import cn.acheng1314.trans.service.ITransTtChannelWordsService;
import cn.acheng1314.trans.service.ITransTtWordsService;
import cn.acheng1314.trans.vo.TransChannelsVO;
import cn.acheng1314.trans.vo.TransTtWordsInvokeDetailVO;
import cn.acheng1314.trans.vo.TransTtWordsPageVO;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * @Title: TT翻译词典服务
 * @Author: X-TAN
 * @Date: 2020/6/12 20:26
 */
@Slf4j
@RestController
@RequestMapping("trans/ttWords/")
public class TransTtWordsController {

    @Autowired
    private TransChannelMapper transChannelMapper;

    @Autowired
    private ITransTtWordsService transTtWordsService;

    @Autowired
    private ITransLangService transLangService;

    @Autowired
    private ITransTtChannelWordsService transTtChannelWordsService;

    @Autowired
    private ChannelCache channelCache;

    @Autowired
    private ChannelsLanguageCache channelsLanguageCache;

    /**
     * 增加术语
     *
     * @param dto
     * @return
     */
    @PostMapping("put")
    public ResponseWrap<Boolean> put(@RequestBody @Validated TransTtWordsPutDTO dto) {
        transTtWordsService.put(new HashSet<>(dto.getChannelIds()), JSON.parseObject(JSON.toJSONString(dto), TransTtWords.class));
        return ResponseWrap.<Boolean>instance().ok();
    }

    /**
     * 删除术语
     *
     * @param dto
     * @return
     */
    @PostMapping("del")
    public ResponseWrap<Boolean> del(@RequestBody @Validated TransTtWordsDelDTO dto) {
        transTtWordsService.del(dto.getId());
        return ResponseWrap.<Boolean>instance().ok();
    }

    /**
     * 分页查询
     *
     * @param dto
     * @return
     */
    @PostMapping("page")
    public ResponseWrap<PageVo<TransTtWordsPageVO>> page(@RequestBody @Validated TransTtWordsPageDTO dto) {
        IPage<TransTtWords> page = transTtWordsService.page(new Page<TransTtWords>(dto.getPageNum(), dto.getPageSize()), Wrappers.<TransTtWords>lambdaQuery()
                .eq(null != dto.getFromId(), TransTtWords::getFromId, dto.getFromId())
                .eq(null != dto.getToId(), TransTtWords::getToId, dto.getToId()));
        IPage<TransTtWordsPageVO> convert = page.convert(item -> {
            TransTtWordsPageVO pageVO = new TransTtWordsPageVO();
            pageVO.setId(item.getId());
            pageVO.setCreateTime(item.getCreateTime());
            pageVO.setFromId(item.getFromId());
            pageVO.setToId(item.getToId());
            pageVO.setFromText(item.getFromText());
            pageVO.setToText(item.getToText());
            pageVO.setFromLangName(transLangService.getById(item.getFromId()).getLangNameZh());
            pageVO.setToLangName(transLangService.getById(item.getToId()).getLangNameZh());
            return pageVO;
        });
        return ResponseWrap.<TransTtWordsPageVO>instance().coverToPage(convert, "success");
    }

    /**
     * 术语录入翻译通道详情
     *
     * @param dto
     * @return
     */
    @PostMapping("wordInvokeDetail")
    public ResponseWrap<List<TransTtWordsInvokeDetailVO>> wordInvokeDetail(@RequestBody @Validated TransTtWordsInvokeDetailDTO dto) {
        List<TransTtChannelWords> list = transTtChannelWordsService.list(Wrappers.<TransTtChannelWords>lambdaQuery()
                .eq(TransTtChannelWords::getWordId, dto.getId())
        );
        List<TransTtWordsInvokeDetailVO> collect = list.stream().map(item -> {
            TransTtWordsInvokeDetailVO detail = new TransTtWordsInvokeDetailVO();
            detail.setStatus(item.getStatus());
            detail.setMsg(item.getMsg());
            detail.setChannelName(channelCache.getTransChannel(channelCache.getChannel(item.getChannelId())).getChannelName());
            return detail;
        }).collect(Collectors.toList());
        return ResponseWrap.<List<TransTtWordsInvokeDetailVO>>instance().ok(collect);
    }

    /**
     * 查询支持翻译类型语言的翻译通道
     */
    @PostMapping("supportChannels")
    public ResponseWrap<List<TransChannelsVO>> ttWordsSupportChannels(@RequestBody @Validated TransTtWordsSupportChannelsDTO dto) {
        Assert.check(dto.getFromId().equals(dto.getToId()), "源语言不能与目标语言相同");
        Assert.check(dto.getFromText().equals(dto.getToText()), "源语言文本不能与目标语言文本相同");
        Assert.check(0 == dto.getFromId(), "源语言id不能为0");
        Assert.check(null == dto.getToId() || 0 == dto.getToId(), "TT翻译需要指定目标语言id，或目标语言id不能为0");
        Assert.check(!"ADD".equals(dto.getType()) && !"EDIT".equals(dto.getType()), "type必须为，ADD|EDIT其中一种");
        //查询该术语是否已经存在
        TransTtWords one = transTtWordsService.getOne(Wrappers.<TransTtWords>lambdaQuery()
                .eq(TransTtWords::getFromText, dto.getFromText())
                .eq(TransTtWords::getToText, dto.getToText()));
        Assert.check("ADD".equals(dto.getType()) && null != one, "添加的文本已经存在！");

        //该术语是否已经在翻译通道进行录入过
        List<TransTtChannelWords> list = transTtChannelWordsService.list(Wrappers.<TransTtChannelWords>lambdaQuery()
                .eq(TransTtChannelWords::getWordId, null == one ? null : one.getId())
                .eq(TransTtChannelWords::getStatus, Boolean.TRUE)
        );
        //得到上送该术语成功的翻译通道
        Set<Integer> channelSet = list.stream().map(TransTtChannelWords::getChannelId).collect(Collectors.toSet());

        List<TransChannelsVO> channelList = transChannelMapper.selectList(null).stream()
                .filter(item -> TranslatorNameEnum.NIU.name().equals(item.getChannelCode()))
                .filter(item -> !channelSet.contains(item.getId()))
                .filter(item -> channelsLanguageCache.existLanguage(channelCache.getChannel(item.getId()), TranslationModeEnum.TT, dto.getFromId(), dto.getToId()))
                .map(TransChannelsVO::convert)
                .collect(Collectors.toList());
        return ResponseWrap.<List<TransChannelsVO>>instance().ok(channelList, "成功");
    }
}
