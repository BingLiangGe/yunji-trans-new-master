package cn.acheng1314.trans.service;

import cn.acheng1314.device.constant.SkydriveTypeEnum;
import cn.acheng1314.trans.dto.AsyncTaskUseRecordSubTaskPageDTO;
import cn.acheng1314.trans.entity.TransAsyncSubTask;
import cn.acheng1314.trans.entity.TransCloudFile;
import cn.acheng1314.trans.vo.AsyncTaskSkyDriveUseRecordSubTaskPageVO;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import lombok.SneakyThrows;
import org.springframework.scheduling.annotation.Async;

import java.math.BigDecimal;

public interface ITransAsyncSubTaskService extends IService<TransAsyncSubTask> {

    /**
     * 异步删除文件
     *
     * @param id
     */
    @Async
    void delFile(String id);

    /**
     * 预保存并返回翻译目标文件对象
     *
     * @param sourcesTask      源文本文件对象
     * @param targetLanguageId 目标翻译语言id
     * @param targetFileName   目标文件名
     * @return
     */
    TransAsyncSubTask translateTask(TransAsyncSubTask sourcesTask, Integer targetLanguageId, String targetFileName);

    /**
     * 异步翻译文件，并上传文件流至OSS
     *
     * @param sourcesTask
     * @param targetTask
     */
    @Async
    @SneakyThrows
    void translateTaskRun(TransAsyncSubTask sourcesTask, TransAsyncSubTask targetTask);

    /**
     * 减少网盘余额
     *
     * @param type
     * @param fileSize
     * @param task
     */
    void skyDriveConsume(SkydriveTypeEnum type, BigDecimal fileSize, TransAsyncSubTask task);

    void skyDriveConsume(SkydriveTypeEnum type, BigDecimal fileSize, TransAsyncSubTask task, TransCloudFile transCloudFile);

    /**
     * 网盘使用记录子任务查询
     */
    IPage<AsyncTaskSkyDriveUseRecordSubTaskPageVO> subTaskUseRecord(AsyncTaskUseRecordSubTaskPageDTO dto);
}