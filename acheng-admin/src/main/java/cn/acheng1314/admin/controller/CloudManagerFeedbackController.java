package cn.acheng1314.admin.controller;

import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.user.dto.LoginFailedRecordAddDTO;
import cn.acheng1314.user.dto.LoginFailedRecordPageDTO;
import cn.acheng1314.user.entity.CloudManagerFeedback;
import cn.acheng1314.user.feign.RemoteCloudManagerFeedbackApi;
import cn.acheng1314.user.vo.CloudManagerFeedbackVo;
import io.swagger.annotations.Api;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Api(tags = "用户问题反馈")
@RequestMapping("/managerFeedback")
public class CloudManagerFeedbackController {
    @Autowired
    private RemoteCloudManagerFeedbackApi remoteCloudManagerFeedbackApi;

    @PostMapping("getPage")
    public ResponseWrap<PageVo<CloudManagerFeedbackVo>> add(@RequestBody LoginFailedRecordPageDTO dto) {
        return remoteCloudManagerFeedbackApi.page(dto);
    }

    @PostMapping("getById")
    public ResponseWrap<CloudManagerFeedbackVo> getById(@RequestBody LoginFailedRecordAddDTO dto) {
        return remoteCloudManagerFeedbackApi.getById(dto);
    }

    @PostMapping("updateById")
    public ResponseWrap<Void> updateById(@RequestBody CloudManagerFeedback dto) {
        return remoteCloudManagerFeedbackApi.updateById(dto);
    }

}
