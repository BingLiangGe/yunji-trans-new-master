package cn.acheng1314.trans.feign;

import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.trans.dto.*;
import cn.acheng1314.trans.entity.TransAsrLog;
import cn.acheng1314.trans.vo.TransTtLogVO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseBody;

/**
 * asr日志服务接口
 */
@FeignClient(contextId = "remoteAsrLogService", value = "acheng-trans")
public interface RemoteAsrLogApi {

    @PostMapping("/log/asr/add")
    @ResponseBody
    ResponseWrap<Boolean> add(@Validated @RequestBody TransAsrLogDTO dto);

    @PostMapping("/log/asr/update")
    @ResponseBody
    ResponseWrap<Boolean> update(@Validated @RequestBody UpdateTransAsrLogDTO dto);

    @PostMapping("/log/asr/del")
    @ResponseBody
    ResponseWrap<Boolean> del(@Validated @RequestBody DelAsrLogDTO dto);

    @PostMapping("/log/asr/page")
    @ResponseBody
    ResponseWrap<PageVo<TransTtLogVO>> listByPage(@Validated @RequestBody AsrLogPageDTO dto);

    @PostMapping("/log/asr/getById")
    @ResponseBody
    ResponseWrap<TransAsrLog> getById(@Validated @RequestBody TransTTLogGetDTO dto);
}
