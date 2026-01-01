package cn.acheng1314.im.service.impl;

import cn.acheng1314.im.entity.ApplyRecord;
import cn.acheng1314.im.enums.ApplyStatusEnum;
import cn.acheng1314.im.mapper.ApplyRecordMapper;
import cn.acheng1314.im.service.IApplyRecordService;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author fangjiawen
 * @date 2021/1/4 15:24
 * @Description:
 */
@Service
public class ApplyRecordServiceImpl extends ServiceImpl<ApplyRecordMapper, ApplyRecord> implements IApplyRecordService {

    @Override
    public List<ApplyRecord> getApplyList(String userId) {
        return this.list(Wrappers.<ApplyRecord>lambdaQuery().eq(ApplyRecord::getReceiver, userId));
    }

    @Override
    public List<ApplyRecord> getSendApplyList(String userId) {
        return this.list(Wrappers.<ApplyRecord>lambdaQuery().eq(ApplyRecord::getSender, userId));
    }

    @Override
    public ApplyRecord getRecordById(String applyId) {
        return this.getOne(Wrappers.<ApplyRecord>lambdaQuery().eq(ApplyRecord::getId, applyId).eq(ApplyRecord::getStatus, ApplyStatusEnum.UNPROCESSED.getStatus()));
    }
}
