package cn.acheng1314.trans.feign;

import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.trans.dto.*;
import cn.acheng1314.trans.entity.TransAsyncDocTask;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseBody;

/**
 * 文档翻译服务
 */
@FeignClient(contextId = "remoteAsyncDocTaskApi", value = "acheng-trans")
public interface RemoteAsyncDocTaskApi {

    @PostMapping("/asyncDoc/transfer/getPage")
    @ResponseBody
    ResponseWrap getPage(@Validated @RequestBody TransAsyncDocTask pageDTO);

    @PostMapping("/asyncDoc/transfer/createTask")
    @ResponseBody
    ResponseWrap createTask(@Validated @RequestBody CreateAsyncDocTaskDTO dto);

    @PostMapping("/asyncDoc/transfer/getTaskList")
    @ResponseBody
    ResponseWrap getTaskList(@Validated @RequestBody TransAsyncDocTask dto);

    @PostMapping("/asyncDoc/transfer/del")
    @ResponseBody
    ResponseWrap del(@Validated @RequestBody TransAsyncDocTask task);

    @PostMapping("/asyncDoc/transfer/updateName")
    @ResponseBody
    ResponseWrap updateName(@Validated @RequestBody TransAsyncDocTask task);
}
