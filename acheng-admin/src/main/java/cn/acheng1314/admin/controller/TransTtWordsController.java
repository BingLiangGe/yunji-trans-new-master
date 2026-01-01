package cn.acheng1314.admin.controller;

import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.trans.dto.*;
import cn.acheng1314.trans.feign.RemoteTransTtWordsApi;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @Title: TT翻译词典服务
 * @Author: X-TAN
 * @Date: 2020/6/12 20:26
 */
@RestController
@RequestMapping("trans/ttWords/")
public class TransTtWordsController {

    @Autowired
    private RemoteTransTtWordsApi remoteTransTtWordsApi;

    /**
     * 增加术语
     *
     * @param dto
     * @return
     */
    @PostMapping("put")
    public ResponseWrap put(@RequestBody @Validated TransTtWordsPutDTO dto) {
        return remoteTransTtWordsApi.put(dto);
    }

    /**
     * 删除术语
     *
     * @param dto
     * @return
     */
    @PostMapping("del")
    public ResponseWrap del(@RequestBody @Validated TransTtWordsDelDTO dto) {
        return remoteTransTtWordsApi.del(dto);
    }

    /**
     * 分页查询
     *
     * @param dto
     * @return
     */
    @PostMapping("page")
    public ResponseWrap page(@RequestBody @Validated TransTtWordsPageDTO dto) {
        return remoteTransTtWordsApi.page(dto);
    }

    /**
     * 术语录入翻译通道详情
     *
     * @param dto
     * @return
     */
    @PostMapping("wordInvokeDetail")
    public ResponseWrap wordInvokeDetail(@RequestBody @Validated TransTtWordsInvokeDetailDTO dto) {
        return remoteTransTtWordsApi.wordInvokeDetail(dto);
    }

    /**
     * 查询支持翻译类型语言的翻译通道
     */
    @PostMapping("supportChannels")
    public ResponseWrap supportChannels(@RequestBody @Validated TransTtWordsSupportChannelsDTO dto) {
        return remoteTransTtWordsApi.supportChannels(dto);
    }

}
