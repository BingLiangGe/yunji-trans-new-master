package cn.acheng1314.im.service;

import cn.acheng1314.im.entity.ApplyRecord;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

public interface IApplyRecordService extends IService<ApplyRecord> {

    /**
     * 获取我收到的申请列表
     *
     * @param userId
     * @return
     */
    List<ApplyRecord> getApplyList(String userId);

    /**
     * 获取我的申请列表
     *
     * @param userId
     * @return
     */
    List<ApplyRecord> getSendApplyList(String userId);

    /**
     * 根据申请id获取未处理的申请记录
     *
     * @param applyId
     * @return
     */
    ApplyRecord getRecordById(String applyId);
}
