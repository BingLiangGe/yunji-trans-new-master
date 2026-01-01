package cn.acheng1314.trans.service.impl;

import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import acheng1314.cn.util.SnowFlake;
import cn.acheng1314.aliyun.enums.OSSYunJiSpeechFolderEnum;
import cn.acheng1314.device.constant.SkydriveTypeEnum;
import cn.acheng1314.device.entity.Device;
import cn.acheng1314.trans.dto.CreateAsyncDocTaskDTO;
import cn.acheng1314.trans.dto.CreateAsyncDocTaskPageDTO;
import cn.acheng1314.trans.dto.TTFileResDTO;
import cn.acheng1314.trans.dto.TransDocReqDTO;
import cn.acheng1314.trans.entity.TransAsyncDocSubTask;
import cn.acheng1314.trans.entity.TransAsyncDocTask;
import cn.acheng1314.trans.enums.AsyncTransferStatusEnum;
import cn.acheng1314.trans.enums.TranslateStatusEnum;
import cn.acheng1314.trans.mapper.TransAsyncDocTaskMapper;
import cn.acheng1314.trans.service.ITransAsyncDocSubTaskService;
import cn.acheng1314.trans.service.ITransAsyncDocTaskService;
import cn.acheng1314.trans.service.ITransDocumentService;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Optional;

@Slf4j
@Service
public class TransAsyncDocTaskServiceImpl extends ServiceImpl<TransAsyncDocTaskMapper, TransAsyncDocTask> implements ITransAsyncDocTaskService {

    @Autowired
    private ITransAsyncDocSubTaskService transAsyncDocSubTaskService;

    @Autowired
    private ITransDocumentService transDocumentService;

    @Override
    public TransAsyncDocTask createTask(CreateAsyncDocTaskDTO dto, Integer regionId) {
        TransAsyncDocTask one = this.getOne(Wrappers.<TransAsyncDocTask>lambdaQuery()
                .eq(TransAsyncDocTask::getFilePath, dto.getFilePath()));
        if (null != one) return one;

        //保存异步转写任务记录入库
        TransAsyncDocTask transAsyncDocTask = TransAsyncDocTask.builder()
                .skyDriveType(SkydriveTypeEnum.LOCAL.getCode())
                .deviceTag(dto.getDeviceTag())
                .status(AsyncTransferStatusEnum.STARTED.getStatus())
                .msg(AsyncTransferStatusEnum.STARTED.getDesc())
                .regionId(regionId)
                .fileName(dto.getFileName())
                .fileSize(dto.getFileSize())
                .langId(dto.getSourceLanguageId())
                .taskNo(SnowFlake.nextId() + "")
                .filePath(dto.getFilePath())
                .build();
        save(transAsyncDocTask);
        return transAsyncDocTask;
    }

    @Async
    @Override
    public void transferAndUpload(String oss, OSSYunJiSpeechFolderEnum folder, CreateAsyncDocTaskDTO dto, Device device, TransAsyncDocTask task) {
        TransAsyncDocSubTask transAsyncDocSubTask = new TransAsyncDocSubTask();
        TTFileResDTO dogFileResDTO = new TTFileResDTO();
        try {
            //预生成子任务 保存
            transAsyncDocSubTask = buildSubTask(device.getTag(), device.getRegionId(), TranslateStatusEnum.DOING, task, dogFileResDTO);

            //封装翻译对象
            TransDocReqDTO build = TransDocReqDTO.builder()
                    .fileUrl(oss)
                    .fileName(dto.getFileName())
                    .fromId(dto.getSourceLanguageId())
                    .toId(dto.getTargetLanguageId())
                    .deviceTag(dto.getDeviceTag())
                    .fileSize(dto.getFileSize())
                    .fileType(dto.getFileType())
                    .folder(dto.getFolder())
                    .fileKey(dto.getKey())
                    .build();
            //发起翻译狗文档翻译
            log.info("doc翻译请求翻译参数{}：", build);
            dogFileResDTO = transDocumentService.transDoc(build);
            log.info("doc翻译结果{}：", dogFileResDTO);

            //更新结果
            transAsyncDocSubTask = buildSubTask(device.getTag(), device.getRegionId(), TranslateStatusEnum.SUCCESS, task, dogFileResDTO);
            //修改主任务状态
            update(Wrappers.<TransAsyncDocTask>lambdaUpdate()
                    .set(TransAsyncDocTask::getStatus, AsyncTransferStatusEnum.FINISH.getStatus())
                    .set(TransAsyncDocTask::getMsg, AsyncTransferStatusEnum.FINISH.getDesc())
                    .eq(TransAsyncDocTask::getTaskNo, task.getTaskNo()));
        } catch (Exception | UnsatisfiedLinkError e) {
            log.error("-----异步转写失败,e:{}", e.getMessage());
            updateStatus(task.getTaskNo(), AsyncTransferStatusEnum.FAILED.getDesc(), AsyncTransferStatusEnum.FAILED);
            transAsyncDocSubTaskService.update(Wrappers.<TransAsyncDocSubTask>lambdaUpdate()
                    .eq(TransAsyncDocSubTask::getId, transAsyncDocSubTask.getId())
                    .set(TransAsyncDocSubTask::getMsg, TranslateStatusEnum.FAIL.getDesc())
                    .set(TransAsyncDocSubTask::getStatus, TranslateStatusEnum.FAIL.name()));
        }
    }

    private void updateStatus(String taskNo, String desc, AsyncTransferStatusEnum failed) {
        //如果状态是完成状态，或者数据库状态值与传入状态值相等则不进行更新
        Optional.ofNullable(getById(taskNo))
                .filter(task -> !task.getStatus().equals(AsyncTransferStatusEnum.FINISH.getStatus()))
                .filter(task -> !task.getStatus().equals(failed.getStatus()))
                .ifPresent(task -> update(Wrappers.<TransAsyncDocTask>lambdaUpdate()
                                .set(TransAsyncDocTask::getStatus, failed.getStatus())
                                .set(TransAsyncDocTask::getMsg, StringUtils.isNotBlank(desc) ? desc : failed.getDesc())
                                .set(TransAsyncDocTask::getUpdateTime, LocalDateTime.now())
                                .eq(TransAsyncDocTask::getTaskNo, taskNo)
                        )
                );

    }

    @Override
    public ResponseWrap<PageVo<TransAsyncDocTask>> pageList(CreateAsyncDocTaskPageDTO pageDTO) {
        IPage<TransAsyncDocTask> pages = page(new Page<>(pageDTO.getPageNum(), pageDTO.getPageSize()),
                Wrappers.<TransAsyncDocTask>lambdaQuery()
                        .eq(TransAsyncDocTask::getIsDel, false)
                        .orderByDesc(TransAsyncDocTask::getCreateTime));
        return ResponseWrap.<TransAsyncDocTask>instance().coverToPage(pages, "查询成功");
    }

    /**
     * 文本记录保存
     *
     * @param deviceTag
     * @return
     */
    private TransAsyncDocSubTask buildSubTask(String deviceTag, Integer regionId, TranslateStatusEnum statusEnum, TransAsyncDocTask task, TTFileResDTO dogFileResDTO) {
        TransAsyncDocSubTask transAsyncDocSubTask = TransAsyncDocSubTask.builder()
                .id(SnowFlake.nextId() + "")
                .taskNo(task.getTaskNo())
                .deviceTag(deviceTag)
                .regionId(regionId)
                .isTransferTxt(Boolean.TRUE)
                .isDel(Boolean.FALSE)
                .status(statusEnum.name())
                .msg(statusEnum.getDesc())
                .orderNo(dogFileResDTO.getOrderNo())
                .build();
        transAsyncDocSubTaskService.saveOrUpdate(transAsyncDocSubTask);
        return transAsyncDocSubTask;
    }


}
