package cn.acheng1314.trans.feign;


import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.trans.dto.TransCommonAnswerAddDTO;
import cn.acheng1314.trans.dto.TransCommonAnswerDeleteDTO;
import cn.acheng1314.trans.dto.TransCommonAnswerListDTO;
import cn.acheng1314.trans.dto.TransCommonAnswerUpdateDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(value = "acheng-trans", contextId = "remoteTransCommonAnswerApi")
public interface RemoteTransCommonAnswerApi {

    @PostMapping("/trans/common/answer/update")
    ResponseWrap update(@RequestBody @Validated TransCommonAnswerUpdateDTO dto);

    @PostMapping("/trans/common/answer/add")
    ResponseWrap add(@RequestBody @Validated TransCommonAnswerAddDTO dto);

    @PostMapping("/trans/common/answer/delete")
    ResponseWrap delete(@RequestBody @Validated TransCommonAnswerDeleteDTO dto);

    @PostMapping("/trans/common/answer/list")
    ResponseWrap list(@RequestBody @Validated TransCommonAnswerListDTO dto);
}
