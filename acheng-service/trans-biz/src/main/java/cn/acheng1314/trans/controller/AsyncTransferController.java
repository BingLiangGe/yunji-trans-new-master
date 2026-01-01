package cn.acheng1314.trans.controller;

import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import acheng1314.cn.util.Assert;
import cn.acheng1314.aliyun.OSSClient;
import cn.acheng1314.aliyun.enums.OSSBucketEnum;
import cn.acheng1314.aliyun.enums.OSSYunJiSpeechFolderEnum;
import cn.acheng1314.device.dto.GetDeviceByTagDTO;
import cn.acheng1314.device.entity.Device;
import cn.acheng1314.device.entity.DeviceCloudFolder;
import cn.acheng1314.device.feign.RemoteDeviceApi;
import cn.acheng1314.region.dto.GetRegionDTO;
import cn.acheng1314.region.feign.RemoteProviderApi;
import cn.acheng1314.region.vo.ServiceProviderVO;
import cn.acheng1314.trans.dto.*;
import cn.acheng1314.trans.entity.TransAsyncSubTask;
import cn.acheng1314.trans.entity.TransAsyncTask;
import cn.acheng1314.trans.enums.TranslationModeEnum;
import cn.acheng1314.trans.enums.TranslatorNameEnum;
import cn.acheng1314.trans.service.ITransAsyncSubTaskService;
import cn.acheng1314.trans.service.ITransAsyncTaskService;
import cn.acheng1314.trans.service.ITransCloudFileService;
import cn.acheng1314.trans.enums.AsyncTransferStatusEnum;
import cn.acheng1314.trans.enums.TranslateStatusEnum;
import cn.acheng1314.trans.translation.TranslatorElection;
import cn.acheng1314.trans.translation.transfer.AsyncTransfer;
import cn.acheng1314.trans.vo.AsyncTaskSkyDriveUseRecordSubTaskPageVO;
import cn.acheng1314.trans.vo.AsyncTaskSkyDriveUseRecordTaskPageVO;
import cn.acheng1314.trans.vo.AsyncTaskVoiceUseRecordPageVO;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @Title: 异步转写接口
 * @Author: X-TAN
 * @Date: 2020/6/5 22:08
 */
@Slf4j
@RestController
@RequestMapping("async/transfer")
public class AsyncTransferController {

    @Autowired
    private ITransAsyncTaskService transAsyncTaskService;

    @Autowired
    private ITransAsyncSubTaskService transAsyncSubTaskService;

    @Autowired
    private ITransCloudFileService transCloudFileService;

    @Autowired
    private RemoteDeviceApi remoteDeviceApi;

    @Autowired
    private RemoteProviderApi remoteProviderApi;

    @Autowired
    private TranslatorElection translatorElection;

    @Autowired
    private AsyncTransfer asyncTransfer;

    @ApiOperation("创建异步转写任务")
    @PostMapping("createTask")
    public ResponseWrap createTask(@Validated @RequestBody CreateAsyncTaskDTO dto) throws Exception {
        log.info("创建异步转写任务 -> 接收请求参数为：{}", JSON.toJSONString(dto));
        //校验音频格式，并获取音频格式
//        String fileFormat = transCloudFileService.getFileFormat(dto.getFileName());
        Device device = remoteDeviceApi.getDeviceByTag(GetDeviceByTagDTO.builder().deviceTag(dto.getDeviceTag()).build()).getData();
        //检查余额是否充足
//        transAsyncTaskService.checkBalance(dto.getDeviceTag(), device.getRegionId(), dto.getTime(), dto.getFileSize());
        //获取服务商提供的OSS地址
        ServiceProviderVO providerVO = remoteProviderApi.getProviderByRegionId(GetRegionDTO.builder().regionId(device.getRegionId()).build()).getData();
        OSSYunJiSpeechFolderEnum folder = OSSYunJiSpeechFolderEnum.getFolder(dto.getFolder());
        //判断文件是否存在
        Assert.check(!OSSClient.Builder(OSSBucketEnum.YJ_SPEECH_HK, providerVO.getOss()).exist(folder, dto.getKey(), true), "该文件不存在，请检查文件是否已经上传成功。");
        //选举转写asr翻译者
        TranslatorNameEnum translatorNameEnum = translatorElection.election(dto.getDeviceTag(), TranslationModeEnum.ASR, dto.getLanguageId(), dto.getLanguageId(), dto.getFileType());
        //保存转写记录
        TransAsyncTask task = transAsyncTaskService.createTask(dto, translatorNameEnum, device.getRegionId());
        //接受转写成功，减少语音包余额
        if (AsyncTransferStatusEnum.STARTED.getStatus().equals(task.getStatus())) {
//            transAsyncTaskService.consume(task);
            JSONObject jsonObject = new JSONObject();
            jsonObject.put("taskNo", task.getTaskNo());
            //调用异步线程，发起异步转写
            transAsyncTaskService.transferAndUpload(providerVO.getOss(), folder, translatorNameEnum, dto, device, task);
            return ResponseWrap.instance().ok(jsonObject);
        }
        return ResponseWrap.instance().initHttpCode(HttpStatus.BAD_REQUEST, "转写失败");
    }

    @PostMapping("reTransfer")
    public ResponseWrap reTransfer(@Validated @RequestBody CreateAsyncTaskDTO dto) throws Exception {
        if(StringUtils.isBlank(dto.getTaskNo())){
            return ResponseWrap.instance().initHttpCode(HttpStatus.BAD_REQUEST, "任务订单号不能为空");
        }
        log.info("重新异步转写任务 -> 接收请求参数为：{}", JSON.toJSONString(dto));
        //校验音频格式，并获取音频格式
//        String fileFormat = transCloudFileService.getFileFormat(dto.getFileName());
        Device device = remoteDeviceApi.getDeviceByTag(GetDeviceByTagDTO.builder().deviceTag(dto.getDeviceTag()).build()).getData();
        //检查余额是否充足
//        transAsyncTaskService.checkBalance(dto.getDeviceTag(), device.getRegionId(), dto.getTime(), dto.getFileSize());
        //获取服务商提供的OSS地址
        ServiceProviderVO providerVO = remoteProviderApi.getProviderByRegionId(GetRegionDTO.builder().regionId(device.getRegionId()).build()).getData();
        OSSYunJiSpeechFolderEnum folder = OSSYunJiSpeechFolderEnum.getFolder(dto.getFolder());
        //判断文件是否存在
        Assert.check(!OSSClient.Builder(OSSBucketEnum.YJ_SPEECH_HK, providerVO.getOss()).exist(folder, dto.getKey(), true), "该文件不存在，请检查文件是否已经上传成功。");
        //选举转写asr翻译者
        TranslatorNameEnum translatorNameEnum = translatorElection.election(dto.getDeviceTag(), TranslationModeEnum.ASR, dto.getLanguageId(), dto.getLanguageId(), dto.getFileType());
        //保存转写记录
        TransAsyncTask task = transAsyncTaskService.getOne(Wrappers.<TransAsyncTask>lambdaQuery().eq(TransAsyncTask::getTaskNo, dto.getTaskNo()));
        //接受转写成功，减少语音包余额
//            transAsyncTaskService.consume(task);
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("taskNo", task.getTaskNo());
        //调用异步线程，发起异步转写
        transAsyncTaskService.reTransfer(providerVO.getOss(), folder, translatorNameEnum, dto, device, task);
        return ResponseWrap.instance().ok(jsonObject);

    }

    @ApiOperation("异步转写文本翻译任务列表")
    @PostMapping("txtPage")
    public ResponseWrap txtList(@Validated @RequestBody AsyncSubTaskPageDTO dto) {
        return ResponseWrap.instance().wrap(transAsyncTaskService.txtList(dto), "成功");
    }

    @ApiOperation("修改文件名称")
    @PostMapping("updateFileName")
    public ResponseWrap<Boolean> updateFileName(@Validated @RequestBody AsyncTaskUpdateFileNameDTO dto) {
        Assert.check(!"xml".equals(dto.getType()) && !"voice".equals(dto.getType()), "type必须为 xml|voice 其中一种");
        transAsyncTaskService.rename(dto);
        return ResponseWrap.<Boolean>instance().ok();
    }

    @ApiOperation("删除转写音频")
    @PostMapping("task/del")
    public ResponseWrap<Boolean> taskDel(@Validated @RequestBody DelTaskDTO dto) {
        transAsyncTaskService.delFile(dto.getId());
        return ResponseWrap.<Boolean>instance().ok();
    }


    @ApiOperation("删除文本文件")
    @PostMapping("subTask/del")
    public ResponseWrap<Boolean> subTaskDel(@Validated @RequestBody DelTaskDTO dto) {
        TransAsyncSubTask subTask = transAsyncSubTaskService.getById(dto.getId());
        Assert.check(Boolean.TRUE.equals(subTask.getIsTransferTxt()), "该文件为音频结果文件，无法删除。如需删除该文件，请删除掉转写音频文件，该文件将随之删除。");
        Assert.isNull(subTask, "传入id错误");
        if (!subTask.getStatus().equals(TranslateStatusEnum.SUCCESS.name())) {
            transAsyncSubTaskService.removeById(dto.getId());

        } else {
            transAsyncSubTaskService.delFile(dto.getId());
            //修改记录为删除
            transAsyncSubTaskService.update(Wrappers.<TransAsyncSubTask>lambdaUpdate()
                    .set(TransAsyncSubTask::getIsDel, Boolean.TRUE)
                    .eq(TransAsyncSubTask::getIsTransferTxt, Boolean.FALSE)
                    .eq(TransAsyncSubTask::getId, dto.getId())
            );
        }
        return ResponseWrap.<Boolean>instance().ok();
    }

    @ApiOperation("文本翻译转写")
    @PostMapping("subTask/translateTask")
    public ResponseWrap<Boolean> translateTask(@Validated @RequestBody CreateAsyncTranslateTaskDTO dto) {
        TransAsyncSubTask sourceTask = transAsyncSubTaskService.getById(dto.getId());
        Assert.isNull(sourceTask, "源文本id不正确");
        if (!sourceTask.getStatus().equals(TranslateStatusEnum.SUCCESS.name())){
            return ResponseWrap.<Boolean>instance().initHttpCode(HttpStatus.BAD_REQUEST, "当前任务未完成");
        }
        TransAsyncSubTask targetTask = transAsyncSubTaskService.translateTask(sourceTask, dto.getTargetLanguageId(), dto.getFileName());
        transAsyncSubTaskService.translateTaskRun(sourceTask, targetTask);
        return ResponseWrap.<Boolean>instance().ok();
    }

    @ApiOperation("语音包使用记录查询")
    @PostMapping("voice/useRecord")
    public ResponseWrap<PageVo<AsyncTaskVoiceUseRecordPageVO>> voiceUseRecord(@Validated @RequestBody AsyncTaskUseRecordPageDTO dto) {
        return ResponseWrap.<AsyncTaskVoiceUseRecordPageVO>instance().coverToPage(transAsyncTaskService.voiceUseRecord(dto));
    }

    @ApiOperation("网盘使用记录查询")
    @PostMapping("skyDrive/taskUseRecord")
    public ResponseWrap<PageVo<AsyncTaskSkyDriveUseRecordTaskPageVO>> skyDriveUseRecord(@Validated @RequestBody AsyncTaskUseRecordPageDTO dto) {
        return ResponseWrap.<AsyncTaskSkyDriveUseRecordTaskPageVO>instance().coverToPage(transAsyncTaskService.skyDriveUseRecord(dto));
    }

    @ApiOperation("网盘使用记录子任务查询")
    @PostMapping("skyDrive/subTaskUseRecord")
    public ResponseWrap<PageVo<AsyncTaskSkyDriveUseRecordSubTaskPageVO>> subTaskUseRecord(@Validated @RequestBody AsyncTaskUseRecordSubTaskPageDTO dto) {
        return ResponseWrap.<AsyncTaskSkyDriveUseRecordSubTaskPageVO>instance().coverToPage(transAsyncSubTaskService.subTaskUseRecord(dto), "成功");
    }


    @ApiOperation("录音转写同步")
    @PostMapping("invoke")
    public ResponseWrap<DeviceCloudFolder> invoke(@RequestBody TransCloudFileDTO dto) {
        log.info("文件云同步 -> 接收请求参数为：{}", JSON.toJSONString(dto));
//        String fileId = transCloudFileService.saveFile(dto);
        //如果有传入转写任务编号，记录下转写任务
        return ResponseWrap.<DeviceCloudFolder>instance().ok(transAsyncTaskService.syncFile(dto));
    }
}
