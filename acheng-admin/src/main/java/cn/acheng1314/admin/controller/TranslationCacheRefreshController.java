package cn.acheng1314.admin.controller;

import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.trans.dto.RealTimeTransferTranslatorCacheUpdateDTO;
import cn.acheng1314.trans.feign.RemoteTranslationCacheApi;
import lombok.AllArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * @Title:
 * @Author: X-TAN
 * @Date: 2020/5/18 10:40
 */
@AllArgsConstructor
@RestController
@RequestMapping("translation/cache")
public class TranslationCacheRefreshController {

    private final RemoteTranslationCacheApi cacheApi;

    /**
     * @return
     */
    @PostMapping("refresh")
    public ResponseWrap<Void> refresh() {
        return cacheApi.refresh();
    }

    @PostMapping("changeRealTimeTransferTranslator")
    ResponseWrap<Boolean> changeRealTimeTransferTranslator(@RequestBody @Validated RealTimeTransferTranslatorCacheUpdateDTO dto) {
        return cacheApi.changeRealTimeTransferTranslator(dto);
    }

    @PostMapping("realTimeTransferTranslator")
    ResponseWrap<String> realTimeTransferTranslator() {
        return cacheApi.realTimeTransferTranslator();
    }
}
