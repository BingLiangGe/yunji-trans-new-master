package cn.acheng1314.trans.feign;

import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.trans.dto.*;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseBody;

/**
 * 文本翻译日志服务
 */
@FeignClient(contextId = "remoteTtLogService", value = "acheng-trans")
public interface RemoteTtLogApi {


    /**
     * 文本翻译日志服务修改
     *
     * @param dto
     * @return
     */
    @PostMapping("/log/tt/update")
    @ResponseBody
    ResponseWrap update(@Validated @RequestBody UpdateTTLogDTO dto);

    /**
     * 文本翻译日志删除
     *
     * @param dto
     * @return
     */
    @PostMapping("/log/tt/del")
    @ResponseBody
    ResponseWrap del(@Validated @RequestBody DelTTLogDTO dto);

    /**
     * 文本翻译日志列表
     *
     * @param dto
     * @return
     */
    @PostMapping("/log/tt/page")
    @ResponseBody
    ResponseWrap listByPage(@Validated @RequestBody TTLogPageDTO dto);


    @PostMapping("/log/tt/getById")
    @ResponseBody
    ResponseWrap getById(@Validated @RequestBody TransTTLogGetDTO dto) ;

}
