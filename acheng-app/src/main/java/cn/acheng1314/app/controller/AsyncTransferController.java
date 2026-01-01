package cn.acheng1314.app.controller;

import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.device.entity.DeviceCloudFolder;
import cn.acheng1314.trans.dto.*;
import cn.acheng1314.trans.entity.TransAsyncDocTask;
import cn.acheng1314.trans.feign.RemoteAsyncDocTaskApi;
import cn.acheng1314.trans.feign.RemoteAsyncTransferTaskApi;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @Title: 异步转写接口
 * @Author: X-TAN
 * @Date: 2020/7/8 16:22
 */
@Slf4j
@RequestMapping("async/transfer")
@RestController
public class AsyncTransferController {

    @Autowired
    private RemoteAsyncTransferTaskApi remoteAsyncTransferTaskApi;

    @Autowired
    private RemoteAsyncDocTaskApi remoteAsyncDocTaskApi;

    @ApiOperation("云文件同步")
    @PostMapping("invoke")
    ResponseWrap<DeviceCloudFolder> invoke(@RequestBody TransCloudFileDTO dto) {
        return remoteAsyncTransferTaskApi.invoke(dto);
    }


    @ApiOperation("云文件组分页查询")
    @PostMapping("groupPage")
    public ResponseWrap groupPage(@RequestBody @Validated TransCloudFilePageDTO dto) {
        return remoteAsyncTransferTaskApi.groupPage(dto);
    }

    @ApiOperation("创建异步转写任务")
    @PostMapping("createTask")
    public ResponseWrap createTask(@Validated @RequestBody CreateAsyncTaskDTO dto) {
        return remoteAsyncTransferTaskApi.createTask(dto);
    }


    @ApiOperation("异步转写文本翻译任务列表")
    @PostMapping("txtPage")
    public ResponseWrap txtList(@Validated @RequestBody AsyncSubTaskPageDTO dto) {
        return remoteAsyncTransferTaskApi.txtList(dto);
    }

    @ApiOperation("修改文件名称")
    @PostMapping("updateFileName")
    public ResponseWrap<Boolean> updateFileName(@Validated @RequestBody AsyncTaskUpdateFileNameDTO dto) {
        return remoteAsyncTransferTaskApi.updateFileName(dto);
    }

    @ApiOperation("删除转写音频")
    @PostMapping("task/del")
    public ResponseWrap<Boolean> taskDel(@Validated @RequestBody DelTaskDTO dto) {
        return remoteAsyncTransferTaskApi.taskDel(dto);
    }


    @ApiOperation("删除文本文件")
    @PostMapping("subTask/del")
    public ResponseWrap<Boolean> subTaskDel(@Validated @RequestBody DelTaskDTO dto) {
        return remoteAsyncTransferTaskApi.subTaskDel(dto);
    }

    @ApiOperation("文本翻译转写")
    @PostMapping("subTask/translateTask")
    public ResponseWrap<Boolean> translateTask(@Validated @RequestBody CreateAsyncTranslateTaskDTO dto) {
        return remoteAsyncTransferTaskApi.translateTask(dto);
    }

    @ApiOperation("语音包使用记录查询")
    @PostMapping("voice/useRecord")
    public ResponseWrap voiceUseRecord(@Validated @RequestBody AsyncTaskUseRecordPageDTO dto) {
        return remoteAsyncTransferTaskApi.voiceUseRecord(dto);

    }

    @ApiOperation("网盘使用记录查询")
    @PostMapping("skyDrive/taskUseRecord")
    public ResponseWrap skyDriveUseRecord(@Validated @RequestBody AsyncTaskUseRecordPageDTO dto) {
        return remoteAsyncTransferTaskApi.skyDriveUseRecord(dto);
    }

    @ApiOperation("网盘使用记录子任务查询")
    @PostMapping("skyDrive/subTaskUseRecord")
    public ResponseWrap skyDriveUseRecord(@Validated @RequestBody AsyncTaskUseRecordSubTaskPageDTO dto) {
        return remoteAsyncTransferTaskApi.skyDriveUseRecord(dto);
    }

    @ApiOperation("文档翻译列表")
    @PostMapping("skyDrive/getTransDocPage")
    public ResponseWrap getTransDocPage(@Validated @RequestBody TransAsyncDocTask dto) {
        return remoteAsyncDocTaskApi.getPage(dto);
    }

    @ApiOperation("创建文档异步转写任务")
    @PostMapping("skyDrive/createTask")
    public ResponseWrap getTransDocPage(@Validated @RequestBody CreateAsyncDocTaskDTO dto) {
        return remoteAsyncDocTaskApi.createTask(dto);
    }

    @ApiOperation("翻译结果列表")
    @PostMapping("skyDrive/getTaskList")
    public ResponseWrap getTaskList(@Validated @RequestBody TransAsyncDocTask dto) {
        return remoteAsyncDocTaskApi.getTaskList(dto);
    }

    @ApiOperation("删除翻译结果文档")
    @PostMapping("skyDrive/del")
    public ResponseWrap del(@Validated @RequestBody TransAsyncDocTask dto) {
        return remoteAsyncDocTaskApi.del(dto);
    }

    @ApiOperation("修改翻译文档名")
    @PostMapping("skyDrive/updateName")
    public ResponseWrap updateName(@Validated @RequestBody TransAsyncDocTask dto) {
        return remoteAsyncDocTaskApi.updateName(dto);
    }

    /**
     * 重新转写
     * @param dto
     * @return
     */
    @PostMapping("/reTransfer")
    ResponseWrap reTransfer(@Validated @RequestBody CreateAsyncTaskDTO dto){
        return remoteAsyncTransferTaskApi.reTransfer(dto);
    }
}
