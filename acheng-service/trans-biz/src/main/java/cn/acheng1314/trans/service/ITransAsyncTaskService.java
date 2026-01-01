package cn.acheng1314.trans.service;

import cn.acheng1314.aliyun.enums.OSSYunJiSpeechFolderEnum;
import cn.acheng1314.device.entity.Device;
import cn.acheng1314.device.entity.DeviceCloudFolder;
import cn.acheng1314.trans.dto.*;
import cn.acheng1314.trans.entity.TransAsyncTask;
import cn.acheng1314.trans.enums.AsyncTransferStatusEnum;
import cn.acheng1314.trans.enums.TranslatorNameEnum;
import cn.acheng1314.trans.vo.AsyncTaskSkyDriveUseRecordTaskPageVO;
import cn.acheng1314.trans.vo.AsyncTaskVoiceUseRecordPageVO;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import org.springframework.scheduling.annotation.Async;

import java.io.IOException;
import java.math.BigDecimal;

/**
 * @Title: 异步转写数据层服务类
 * @Author: X-TAN
 * @Date: 2020/6/6 3:33
 */
public interface ITransAsyncTaskService extends IService<TransAsyncTask> {

    /**
     * 修改任务状态
     *
     * @param taskNo     任务单号
     * @param msg        描述消息
     * @param statusEnum 状态枚举
     */
    void updateStatus(String taskNo, String msg, AsyncTransferStatusEnum statusEnum);

    /**
     * 删除OSS文件
     *
     * @param taskNo
     * @return
     */
    @Async
    void delFile(String taskNo);

    /**
     * 检查余额是否足够支撑本次转写
     *
     * @param deviceTag 设备编号
     * @param regionId  渠道id
     * @param time      转写时长
     * @param fileSize  转写音频文件大小
     */
    void checkBalance(String deviceTag, Integer regionId, BigDecimal time, BigDecimal fileSize);

    /**
     * 转写消费网盘/语音包时长余额
     *
     * @param task 转写任务
     */
    void consume(TransAsyncTask task);


    /**
     * 转写成功的文本文件列表查询
     *
     * @param dto
     * @return
     */
    JSONObject txtList(AsyncSubTaskPageDTO dto);

    /**
     * 语音包使用记录
     *
     * @param dto
     * @return
     */
    IPage<AsyncTaskVoiceUseRecordPageVO> voiceUseRecord(AsyncTaskUseRecordPageDTO dto);

    /**
     * 网盘使用记录
     *
     * @param dto
     * @return
     */
    IPage<AsyncTaskSkyDriveUseRecordTaskPageVO> skyDriveUseRecord(AsyncTaskUseRecordPageDTO dto);


    /**
     * 创建转写任务
     *
     * @param dto
     */
    TransAsyncTask createTask(CreateAsyncTaskDTO dto, TranslatorNameEnum translatorNameEnum, Integer regionId);

    void transferAndUpload(String endpoint, OSSYunJiSpeechFolderEnum folderEnum, TranslatorNameEnum translatorName, CreateAsyncTaskDTO dto, Device device, TransAsyncTask task) throws Exception;

    /**
     * 重新开始转写
     *
     * @param endpoint
     * @param folderEnum
     * @param translatorName
     * @param dto
     * @param device
     * @param task
     * @throws Exception
     */
    void reTransfer(String endpoint, OSSYunJiSpeechFolderEnum folderEnum, TranslatorNameEnum translatorName, CreateAsyncTaskDTO dto, Device device, TransAsyncTask task) throws Exception;

    /**
     * 更改名称
     * @param dto
     */
    void rename(AsyncTaskUpdateFileNameDTO dto);

    /**
     * 同步录音转写文件，返回音频记录
     * @param dto
     * @return
     */
    DeviceCloudFolder syncFile(TransCloudFileDTO dto);
}
