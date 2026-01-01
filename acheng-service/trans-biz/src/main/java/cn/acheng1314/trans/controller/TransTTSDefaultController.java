package cn.acheng1314.trans.controller;

import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.trans.cache.DefaultElectionEnabledCache;
import cn.acheng1314.trans.dto.DelTTSDefaultDTO;
import cn.acheng1314.trans.dto.TransTtsDefaultDTO;
import cn.acheng1314.trans.dto.TtsDefaultPageDTO;
import cn.acheng1314.trans.enums.TranslationModeEnum;
import cn.acheng1314.trans.service.ITransLangTtsDefaultService;
import cn.acheng1314.trans.vo.TransChannelsVO;
import cn.acheng1314.trans.vo.TransTtsDefaultVO;
import com.alibaba.fastjson.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * @Title: 语种默认指定通道配置
 * @Author: X-TAN
 * @Date: 2020/5/26 16:31
 */
@RestController
@RequestMapping("trans/tts/default")
public class TransTTSDefaultController {

    @Autowired
    private ITransLangTtsDefaultService transLangTtsDefaultService;

    @Autowired
    private DefaultElectionEnabledCache defaultElectionEnabledCache;

    /**
     * 添加
     *
     * @return
     */
    @PostMapping("add")
    public ResponseWrap<Void> add(@RequestBody @Validated TransTtsDefaultDTO dto) {
        return transLangTtsDefaultService.add(dto);
    }

    /**
     * 修改
     */
    @PostMapping("update")
    public ResponseWrap<Void> update(@RequestBody @Validated TransTtsDefaultDTO dto) {
        return transLangTtsDefaultService.update(dto);
    }

    /**
     * 删除
     */
    @PostMapping("del")
    public ResponseWrap<Void> del(@RequestBody @Validated DelTTSDefaultDTO dto) {
        return transLangTtsDefaultService.del(dto);
    }


    /**
     * 列表查询
     */
    @PostMapping("page")
    public ResponseWrap<PageVo<TransTtsDefaultVO>> page(@RequestBody @Validated TtsDefaultPageDTO dto) {
        return transLangTtsDefaultService.getPageList(dto);

    }

    /**
     * 语种支持的翻译通道列表
     * @return
     */
    @PostMapping("langChannelsSupport")
    public ResponseWrap<Map<TranslationModeEnum, List<TransChannelsVO>>> langChannelsSupport(@RequestBody JSONObject jsonObject){
        //语种id
        Integer id = jsonObject.getInteger("id");
        return transLangTtsDefaultService.langChannelsSupport(id);
    }

    /**
     * 语种默认指定通道开关
     */
    @PostMapping("changeEnabled")
    public ResponseWrap<Boolean> changeEnabled(@RequestBody JSONObject jsonObject) {
        Boolean enabled = jsonObject.getBoolean("enabled");
        return ResponseWrap.<Boolean>instance().ok(defaultElectionEnabledCache.change(enabled));
    }

    /**
     * 语种默认指定通道开关状态查询
     */
    @PostMapping("enabled")
    public ResponseWrap<Boolean> enabled() {
        return ResponseWrap.<Boolean>instance().ok(defaultElectionEnabledCache.enabled());
    }
}
