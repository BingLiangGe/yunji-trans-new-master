package cn.acheng1314.trans.feign;

import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.trans.dto.*;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseBody;

/**
 * tts日志服务
 */
@FeignClient(contextId = "remoteTtsLogService", value = "acheng-trans")
public interface RemoteTtsLogApi {

    /**
     * tts日志服务添加
     *
     * @param dto
     * @return
     */
    @PostMapping("/log/tts/add")
    @ResponseBody
    ResponseWrap add(@Validated @RequestBody TransTtsLogDTO dto);

    /**
     * tts日志服务修改
     *
     * @param dto
     * @return
     */
    @PostMapping("/log/tts/update")
    @ResponseBody
    ResponseWrap update(@Validated @RequestBody UpdateTtsLogDTO dto);

    /**
     * tts日志删除
     *
     * @param dto
     * @return
     */
    @PostMapping("/log/tts/del")
    @ResponseBody
    ResponseWrap del(@Validated @RequestBody DelTTSLogDTO dto);

    /**
     * tts日志列表
     *
     * @param dto
     * @return
     */
    @PostMapping("/log/tts/page")
    @ResponseBody
    ResponseWrap listByPage(@Validated @RequestBody TtsLogPageDTO dto);


    @PostMapping("/log/tts/getById")
    @ResponseBody
    public ResponseWrap getById(@Validated @RequestBody TransTTLogGetDTO dto);

}
