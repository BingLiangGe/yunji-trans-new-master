package cn.acheng1314.trans.service.impl;

import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import acheng1314.cn.util.Assert;
import cn.acheng1314.trans.cache.ChannelCache;
import cn.acheng1314.trans.cache.ChannelsLanguageCache;
import cn.acheng1314.trans.dto.DelTTSDefaultDTO;
import cn.acheng1314.trans.dto.TransTtsDefaultDTO;
import cn.acheng1314.trans.dto.TtsDefaultPageDTO;
import cn.acheng1314.trans.entity.TransChannel;
import cn.acheng1314.trans.entity.TransLang;
import cn.acheng1314.trans.entity.TransLangWangYou;
import cn.acheng1314.trans.entity.TransTtsDefault;
import cn.acheng1314.trans.enums.TranslationModeEnum;
import cn.acheng1314.trans.enums.TranslatorNameEnum;
import cn.acheng1314.trans.mapper.TransChannelMapper;
import cn.acheng1314.trans.mapper.TransLangMapper;
import cn.acheng1314.trans.mapper.TransTtsDefaultMapper;
import cn.acheng1314.trans.service.ITransLangTtsDefaultService;
import cn.acheng1314.trans.service.ITransLangWangYouService;
import cn.acheng1314.trans.vo.*;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * ASR\TTS语言mybatis服务实现
 */
@Service
@Slf4j
public class TransLangTtsDefaultServiceImpl extends ServiceImpl<TransTtsDefaultMapper, TransTtsDefault> implements ITransLangTtsDefaultService {

    @Autowired
    private ChannelsLanguageCache channelsLanguageCache;

    @Autowired
    private ChannelCache channelCache;

    @Autowired
    private TransChannelMapper transChannelMapper;

    @Autowired
    private TransLangMapper transLangMapper;

    @Autowired
    private ITransLangWangYouService transLangWangYouService;

    /**
     * 语言支持列表
     *
     * @param id
     * @return
     */
    @Override
    public ResponseWrap<Map<TranslationModeEnum, List<TransChannelsVO>>> langChannelsSupport(Integer id) {
        Assert.check(0 == id, "语言id非法，不能为0");
        Map<TranslationModeEnum, List<TransChannelsVO>> map = new HashMap<>();
        Stream.of(TranslationModeEnum.values()).forEach(mode -> map.put(mode,
                Stream.of(TranslatorNameEnum.values())
                        .filter(translatorName -> channelsLanguageCache.existLanguage(id, translatorName, mode))
                        .map(translatorName -> channelCache.getTransChannel(translatorName))
                        .map(transChannel -> TransChannelsVO.builder()
                                .channelId(transChannel.getId())
                                .channelName(transChannel.getChannelName())
                                .channelCode(transChannel.getChannelCode())
                                .build())
                        .collect(Collectors.toList())
                )
        );
        return ResponseWrap.<Map<TranslationModeEnum, List<TransChannelsVO>>>instance().ok(map);
    }

    /**
     * 添加
     *
     * @param dto
     * @return
     * @throws Exception
     */
    @Override
    public ResponseWrap<Void> add(TransTtsDefaultDTO dto) {
        Assert.check(dto.getId() == 0, "添加的语种id不能为0");
        Assert.check(null == transLangMapper.selectById(dto.getId()), "添加的语种id系统不支持");
        if (null != getById(dto.getId())) {
            return ResponseWrap.<Void>instance().initHttpCode(HttpStatus.BAD_REQUEST, "该语种id已经存在，如果有需要请移步修改功能。");
        }
        TransTtsDefault transTtsDefault = JSONObject.parseObject(JSONObject.toJSONString(dto), TransTtsDefault.class);
        save(transTtsDefault);
        return ResponseWrap.<Void>instance().ok();
    }

    /**
     * 修改
     *
     * @param dto
     * @return
     */
    @Override
    public ResponseWrap<Void> update(TransTtsDefaultDTO dto) {
        List<TransChannel> transChannelsModels = transChannelMapper.selectList(null);
        Map<Integer, List<TransChannel>> collect = transChannelsModels.stream().collect(Collectors.groupingBy(TransChannel::getId));
        Assert.check(null != dto.getTtTflag() && !collect.containsKey(dto.getTtTflag()), "ttTfalg非法");
        Assert.check(null != dto.getTtsTflag() && !collect.containsKey(dto.getTtsTflag()), "ttsTfalg非法");
        Assert.check(null != dto.getAsrTflag() && !collect.containsKey(dto.getAsrTflag()), "asrTfalg非法");
        TransTtsDefault transTtsDefault = JSONObject.parseObject(JSONObject.toJSONString(dto), TransTtsDefault.class);
        transTtsDefault.setUpdateTime(LocalDateTime.now());
        saveOrUpdate(transTtsDefault);
        channelsLanguageCache.removeDefaultLanguageCache(dto.getId());
        return ResponseWrap.<Void>instance().ok();
    }

    /**
     * 删除
     *
     * @param dto
     * @return
     * @throws Exception
     */
    @Override
    public ResponseWrap<Void> del(DelTTSDefaultDTO dto) {
        if (CollectionUtils.isNotEmpty(dto.getIds())) {
            //多个删除
            if (dto.getIds().size() > 1) {
                remove(Wrappers.<TransTtsDefault>lambdaUpdate().in(TransTtsDefault::getId, dto.getIds()));
            }
            // 单个删除
            remove(Wrappers.<TransTtsDefault>lambdaUpdate().eq(TransTtsDefault::getId, dto.getIds().get(0)));
        }
        return ResponseWrap.<Void>instance().ok();
    }

    /**
     * 查询列表
     *
     * @param dto
     * @return
     */
    @Override
    public ResponseWrap<PageVo<TransTtsDefaultVO>> getPageList(TtsDefaultPageDTO dto) {
        List<TransChannel> transChannelsModels = transChannelMapper.selectList(null);
        Map<Integer, List<TransChannel>> collect = transChannelsModels.stream().collect(Collectors.groupingBy(TransChannel::getId));
        Page<TransTtsDefault> page = new Page<>(dto.getPageNum(), dto.getPageSize());
        IPage<TransTtsDefault> pageList = page(page, Wrappers.<TransTtsDefault>lambdaQuery()
                .eq(null != dto.getId(), TransTtsDefault::getId, dto.getId())
                .like(null != dto.getLangNameZh(), TransTtsDefault::getLangNameZh, dto.getLangNameZh())
        );

        /**
         * 转换传输对象
         */
        IPage<TransTtsDefaultVO> convert = pageList.convert(transTtsDefault -> {

            TransTtsDefaultVO transTtsDefaultVO = JSON.parseObject(JSON.toJSONString(transTtsDefault), TransTtsDefaultVO.class);
            if (null != transTtsDefaultVO.getTtTflag())
                transTtsDefaultVO.setTtChannelName(collect.get(transTtsDefaultVO.getTtTflag()).get(0).getChannelName());
            if (null != transTtsDefaultVO.getTtsTflag())
                transTtsDefaultVO.setTtsChannelName(collect.get(transTtsDefaultVO.getTtsTflag()).get(0).getChannelName());
            if (null != transTtsDefaultVO.getAsrTflag())
                transTtsDefaultVO.setAsrChannelName(collect.get(transTtsDefaultVO.getAsrTflag()).get(0).getChannelName());
            return transTtsDefaultVO;
        });
        return ResponseWrap.<TransTtsDefaultVO>instance().coverToPage(convert, "默认语言列表");
    }

    public List<TransTtsDefault> getAllLangSupportList() {
        return list();
    }

    @Override
    public ResponseWrap<LangSupportVO> getLangSupport() {
        List<TransTtsDefault> defaults = list();

        List<AllSupportLangVO> allSupportLangVos = defaults.stream().filter(transTtsDefault ->
                null != transTtsDefault.getTtsTflag()
                        && null != transTtsDefault.getTtTflag()
                        && null != transTtsDefault.getAsrTflag()
        ).map(transTtsDefault -> {
            AllSupportLangVO vo = new AllSupportLangVO();
            vo.setId(transTtsDefault.getId());
            vo.setName(transTtsDefault.getLangNameZh());
            return vo;
        }).collect(Collectors.toList());

        List<SomeSupportLangVO> someSupportLangVos = defaults.stream().filter(transTtsDefault ->
                null == transTtsDefault.getTtsTflag()
                        || null == transTtsDefault.getTtTflag()
                        || null == transTtsDefault.getAsrTflag()
        ).map(transTtsDefault -> {
            SomeSupportLangVO vo = new SomeSupportLangVO();
            vo.setId(transTtsDefault.getId());
            vo.setName(transTtsDefault.getLangNameZh());
            vo.setTt(null != transTtsDefault.getTtTflag());
            vo.setTts(null != transTtsDefault.getTtsTflag());
            vo.setAsr(null != transTtsDefault.getAsrTflag());
            return vo;
        }).collect(Collectors.toList());

        LangSupportVO langSupportVO = new LangSupportVO();
        langSupportVO.setAllSupportLangs(allSupportLangVos);
        langSupportVO.setSomeSupportLangs(someSupportLangVos);
        return ResponseWrap.<LangSupportVO>instance().wrap(langSupportVO, "获取语言支持能力成功！");
    }

    @Override
    public List<AllSupportLangVO> getWangYouSupport() {
        List<TransLangWangYou> list = transLangWangYouService.list(Wrappers.<TransLangWangYou>lambdaQuery().eq(TransLangWangYou::getShowState, Boolean.TRUE));

        List<TransLang> transLang = transLangMapper.selectList(Wrappers.lambdaQuery());

        if (CollectionUtils.isEmpty(list)) {
            return null;
        }

        return list.stream().map(item->{
            AllSupportLangVO vo = new AllSupportLangVO();
            vo.setId(item.getId().intValue());
            vo.setName(item.getLangNameEn());

            transLang.forEach(lang->{
                if (lang.getId().equals(item.getLangId())){
                    vo.setImg(lang.getImg());
                }
            });

            return vo;
        }).collect(Collectors.toList());
    }
}
