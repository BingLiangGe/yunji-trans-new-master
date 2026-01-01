package cn.acheng1314.device.controller;

import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.user.dto.LoginFailedRecordAddDTO;
import cn.acheng1314.user.dto.LoginFailedRecordPageDTO;
import cn.acheng1314.user.entity.CloudManagerFeedback;
import cn.acheng1314.user.feign.RemoteCloudManagerFeedbackApi;
import cn.acheng1314.user.vo.CloudManagerFeedbackVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("login/failed/record")
public class FeedBackController {

    @Autowired
    private RemoteCloudManagerFeedbackApi remoteCloudManagerFeedbackApi;

    /**
     * 意见反馈分页查询
     * @param dto
     * @return
     */
    @PostMapping("/page")
    public ResponseWrap<PageVo<CloudManagerFeedbackVo>> page(@Validated @RequestBody LoginFailedRecordPageDTO dto){
        return remoteCloudManagerFeedbackApi.page(dto);
    }

    /**
     * 添加意见反馈
     * @param dto
     * @return
     */
    @PostMapping("/add")
    ResponseWrap<Void> add(@RequestBody LoginFailedRecordAddDTO dto){
        return remoteCloudManagerFeedbackApi.add(dto);
    }

    /**
     * 根据id获取意见反馈
     * @param dto
     * @return
     */
    @PostMapping("/getById")
    ResponseWrap<CloudManagerFeedbackVo> getById(@RequestBody LoginFailedRecordAddDTO dto){
        return remoteCloudManagerFeedbackApi.getById(dto);
    }

    /**
     * 更新意见反馈
     * @param dto
     * @return
     */
    @PostMapping("/updateById")
    ResponseWrap<Void> updateById(@RequestBody CloudManagerFeedback dto){
        return remoteCloudManagerFeedbackApi.updateById(dto);
    }

}
