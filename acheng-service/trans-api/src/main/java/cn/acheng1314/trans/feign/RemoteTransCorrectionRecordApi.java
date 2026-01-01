package cn.acheng1314.trans.feign;

import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.trans.dto.TransCorrectionRecordAddDTO;
import cn.acheng1314.trans.dto.TransCorrectionRecordPageDTO;
import cn.acheng1314.trans.dto.TransCorrectionRecordUpdateDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseBody;

/**
 * 翻译记录修正记录表
 */
@FeignClient(contextId = "remoteTransCorrectionRecordApi", value = "acheng-trans")
public interface RemoteTransCorrectionRecordApi {
    @PostMapping("/trans/correction/add")
    @ResponseBody
    ResponseWrap<Boolean> add(@Validated @RequestBody TransCorrectionRecordAddDTO dto);

    @PostMapping("/trans/correction/page")
    @ResponseBody
    ResponseWrap page(@Validated @RequestBody TransCorrectionRecordPageDTO dto);

    @PostMapping("/trans/correction/updateStatus")
    @ResponseBody
    ResponseWrap updateStatus(@Validated @RequestBody TransCorrectionRecordUpdateDTO dto);

}
