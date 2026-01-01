package cn.acheng1314.trans.service.impl;

import cn.acheng1314.trans.entity.TransAsyncDocSubTask;
import cn.acheng1314.trans.entity.TransCloudFile;
import cn.acheng1314.trans.mapper.TransAsyncDocSubTaskMapper;
import cn.acheng1314.trans.service.ITransAsyncDocSubTaskService;
import cn.acheng1314.trans.service.ITransCloudFileService;
import cn.acheng1314.trans.service.ITransLangService;
import cn.acheng1314.trans.vo.TransAsyncDocSubTaskVO;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;


@Slf4j
@Service
public class TransAsyncDocSubTaskServiceImpl extends ServiceImpl<TransAsyncDocSubTaskMapper, TransAsyncDocSubTask> implements ITransAsyncDocSubTaskService {

    @Autowired
    private ITransCloudFileService transCloudFileService;
    @Autowired
    private ITransLangService transLangService;

    @Override
    public List<TransAsyncDocSubTaskVO> getTaskList(String taskNo) {
        return this.baseMapper.selectList(Wrappers.<TransAsyncDocSubTask>lambdaQuery()
                .eq(TransAsyncDocSubTask::getTaskNo, taskNo)
                .eq(TransAsyncDocSubTask::getIsDel, false)
                .orderByDesc(TransAsyncDocSubTask::getCreateTime)).stream().map(task -> getDocUrl(task)).collect(Collectors.toList());
    }

    //获取cloudFile的文件地址
    private TransAsyncDocSubTaskVO getDocUrl(TransAsyncDocSubTask task) {
        TransAsyncDocSubTaskVO transAsyncDocSubTaskVO = new TransAsyncDocSubTaskVO();
        BeanUtils.copyProperties(task, transAsyncDocSubTaskVO);

        TransCloudFile one = transCloudFileService.getOne(Wrappers.<TransCloudFile>lambdaQuery()
                .eq(TransCloudFile::getFileId, task.getFileId()));
        if (null == one) return transAsyncDocSubTaskVO;
        transAsyncDocSubTaskVO.setUrl(one.getOssUrl());
        return transAsyncDocSubTaskVO;
    }
}