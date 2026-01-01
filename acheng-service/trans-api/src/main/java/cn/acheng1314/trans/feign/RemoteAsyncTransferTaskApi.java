package cn.acheng1314.trans.feign;

import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.device.entity.DeviceCloudFolder;
import cn.acheng1314.trans.dto.*;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseBody;

/**
 * 云文件服务
 */
@FeignClient(contextId = "remoteAsyncTransferApi", value = "acheng-trans")
public interface RemoteAsyncTransferTaskApi {
    @ResponseBody
    @ApiOperation("创建异步转写任务")
    @PostMapping("async/transfer/createTask")
    ResponseWrap createTask(@Validated @RequestBody CreateAsyncTaskDTO dto);

    @ResponseBody
    @ApiOperation("异步转写文本翻译任务列表")
    @PostMapping("async/transfer/txtPage")
    ResponseWrap txtList(@Validated @RequestBody AsyncSubTaskPageDTO dto);


    @ResponseBody
    @ApiOperation("修改文件名称")
    @PostMapping("async/transfer/updateFileName")
    ResponseWrap<Boolean> updateFileName(@Validated @RequestBody AsyncTaskUpdateFileNameDTO dto);


    @ResponseBody
    @ApiOperation("删除转写音频")
    @PostMapping("async/transfer/task/del")
    ResponseWrap<Boolean> taskDel(@Validated @RequestBody DelTaskDTO dto);


    @ApiOperation("删除文本文件")
    @PostMapping("async/transfer/subTask/del")
    ResponseWrap<Boolean> subTaskDel(@Validated @RequestBody DelTaskDTO dto);


    @ApiOperation("文本翻译转写")
    @PostMapping("async/transfer/subTask/translateTask")
    ResponseWrap<Boolean> translateTask(@Validated @RequestBody CreateAsyncTranslateTaskDTO dto);


    @ApiOperation("语音包使用记录查询")
    @PostMapping("async/transfer/voice/useRecord")
    ResponseWrap voiceUseRecord(@Validated @RequestBody AsyncTaskUseRecordPageDTO dto);


    @ApiOperation("网盘使用记录查询")
    @PostMapping("async/transfer/skyDrive/taskUseRecord")
    ResponseWrap skyDriveUseRecord(@Validated @RequestBody AsyncTaskUseRecordPageDTO dto);


    @ApiOperation("网盘使用记录子任务查询")
    @PostMapping("async/transfer/skyDrive/subTaskUseRecord")
    ResponseWrap skyDriveUseRecord(@Validated @RequestBody AsyncTaskUseRecordSubTaskPageDTO dto);


    @ResponseBody
    @ApiOperation("同步云文件")
    @PostMapping("async/transfer/invoke")
    ResponseWrap<DeviceCloudFolder> invoke(@RequestBody TransCloudFileDTO dto);


    @ResponseBody
    @ApiOperation("云文件组分页查询")
    @PostMapping("async/transfer/cloudFile/groupPage")
    ResponseWrap groupPage(@RequestBody @Validated TransCloudFilePageDTO dto);

    /**
     * 重新转写
     * @param dto
     * @return
     */
    @PostMapping("async/transfer/cloudFile/reTransfer")
    ResponseWrap reTransfer(@Validated @RequestBody CreateAsyncTaskDTO dto);
}
