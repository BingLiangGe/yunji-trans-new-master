package cn.acheng1314.user.service;

import acheng1314.cn.model.PageVo;
import cn.acheng1314.user.dto.LoginFailedRecordAddDTO;
import cn.acheng1314.user.dto.LoginFailedRecordPageDTO;
import cn.acheng1314.user.entity.CloudManagerFeedback;
import cn.acheng1314.user.vo.CloudManagerFeedbackVo;
import com.baomidou.mybatisplus.extension.service.IService;

public interface ICLoudManagerFeedbackService extends IService<CloudManagerFeedback> {
    PageVo<CloudManagerFeedbackVo> getPage(LoginFailedRecordPageDTO dto);

    CloudManagerFeedbackVo getInfoById(LoginFailedRecordAddDTO dto);
}
