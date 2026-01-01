package cn.acheng1314.user.feign;

import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.user.dto.LoginFailedRecordAddDTO;
import cn.acheng1314.user.dto.LoginFailedRecordPageDTO;
import cn.acheng1314.user.entity.CloudManagerFeedback;
import cn.acheng1314.user.vo.CloudManagerFeedbackVo;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(contextId = "remoteCloudManagerLoginFailedRecordApi", value = "acheng-user")
public interface RemoteCloudManagerFeedbackApi {

    @PostMapping("cloud/manager/login/failed/record/page")
    ResponseWrap<PageVo<CloudManagerFeedbackVo>> page(@Validated @RequestBody LoginFailedRecordPageDTO dto);

    @PostMapping("cloud/manager/login/failed/record/add")
    ResponseWrap<Void> add(@RequestBody LoginFailedRecordAddDTO dto);

    @PostMapping("cloud/manager/login/failed/record/getById")
    ResponseWrap<CloudManagerFeedbackVo> getById(@RequestBody LoginFailedRecordAddDTO dto);

    @PostMapping("cloud/manager/login/failed/record/updateById")
    ResponseWrap<Void> updateById(@RequestBody CloudManagerFeedback dto);


}
