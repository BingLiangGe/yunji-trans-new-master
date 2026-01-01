package cn.acheng1314.user.controller;

import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.user.dto.LoginFailedRecordAddDTO;
import cn.acheng1314.user.dto.LoginFailedRecordPageDTO;
import cn.acheng1314.user.entity.CloudManagerFeedback;
import cn.acheng1314.user.service.ICLoudManagerFeedbackService;
import cn.acheng1314.user.vo.CloudManagerFeedbackVo;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("cloud/manager/login/failed/record")
public class CloudManagerFeedbackController {

    @Autowired
    private ICLoudManagerFeedbackService cLoudManagerFeedbackService;


    /**
     * 获取反馈列表
     *
     * @param dto
     * @return
     */
    @PostMapping("page")
    public ResponseWrap<PageVo<CloudManagerFeedbackVo>> page(@RequestBody LoginFailedRecordPageDTO dto) {
        return ResponseWrap.<PageVo<CloudManagerFeedbackVo>>instance().ok(cLoudManagerFeedbackService.getPage(dto));
    }

    /**
     * 新增反馈
     *
     * @param dto
     * @return
     */
    @PostMapping("add")
    public ResponseWrap<Void> add(@RequestBody LoginFailedRecordAddDTO dto) {
        CloudManagerFeedback cloudManagerLoginFailedRecord = new CloudManagerFeedback();
        BeanUtils.copyProperties(dto, cloudManagerLoginFailedRecord);
        cLoudManagerFeedbackService.save(cloudManagerLoginFailedRecord);
        return ResponseWrap.<Void>instance().ok();
    }

    /**
     * 获取详情
     *
     * @param dto
     * @return
     */
    @PostMapping("getById")
    public ResponseWrap<CloudManagerFeedbackVo> getById(@RequestBody LoginFailedRecordAddDTO dto) {
        return ResponseWrap.<CloudManagerFeedbackVo>instance().ok(cLoudManagerFeedbackService.getInfoById(dto));
    }

    /**
     * 处理反馈
     *
     * @param dto
     * @return
     */
    @PostMapping("updateById")
    public ResponseWrap<Void> updateById(@RequestBody CloudManagerFeedback dto) {
        //状态置为已处理
        cLoudManagerFeedbackService.update(Wrappers.<CloudManagerFeedback>lambdaUpdate()
                .set(CloudManagerFeedback::getStatus, 1)
                .set(CloudManagerFeedback::getProcessingResults, dto.getProcessingResults())
                .eq(CloudManagerFeedback::getId, dto.getId()));
        return ResponseWrap.<Void>instance().ok();
    }

}
