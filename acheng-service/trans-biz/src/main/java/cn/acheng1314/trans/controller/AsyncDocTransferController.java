package cn.acheng1314.trans.controller;

import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import acheng1314.cn.util.Assert;
import cn.acheng1314.aliyun.OSSClient;
import cn.acheng1314.aliyun.enums.OSSBucketEnum;
import cn.acheng1314.aliyun.enums.OSSYunJiSpeechFolderEnum;
import cn.acheng1314.device.dto.GetDeviceByTagDTO;
import cn.acheng1314.device.entity.Device;
import cn.acheng1314.device.feign.RemoteDeviceApi;
import cn.acheng1314.region.dto.GetRegionDTO;
import cn.acheng1314.region.feign.RemoteProviderApi;
import cn.acheng1314.region.vo.ServiceProviderVO;
import cn.acheng1314.trans.dto.CreateAsyncDocTaskDTO;
import cn.acheng1314.trans.dto.CreateAsyncDocTaskPageDTO;
import cn.acheng1314.trans.entity.TransAsyncDocTask;
import cn.acheng1314.trans.service.ITransAsyncDocSubTaskService;
import cn.acheng1314.trans.service.ITransAsyncDocTaskService;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("asyncDoc/transfer")
public class AsyncDocTransferController {

    @Autowired
    private ITransAsyncDocTaskService transAsyncDocTaskService;

    @Autowired
    private RemoteDeviceApi remoteDeviceApi;

    @Autowired
    private RemoteProviderApi remoteProviderApi;

    @Autowired
    private ITransAsyncDocSubTaskService transAsyncDocSubTaskService;

    @ApiOperation("创建文档异步转写任务")
    @PostMapping("createTask")
    public ResponseWrap createTask(@Validated @RequestBody CreateAsyncDocTaskDTO dto) {
        log.info("创建异步转写任务 -> 接收请求参数为：{}", JSON.toJSONString(dto));
        Device device = remoteDeviceApi.getDeviceByTag(GetDeviceByTagDTO.builder().deviceTag(dto.getDeviceTag()).build()).getData();
        /**
         * 暂不做校验 等代码合并再校验
         */
        //翻译文档 检查余额是否充足
//        transAsyncDocTaskService.checkBalance(dto.getDeviceTag(), device.getRegionId(), dto.getFileSize());

        //获取服务商提供的OSS地址
        ServiceProviderVO providerVO = remoteProviderApi.getProviderByRegionId(GetRegionDTO.builder().regionId(device.getRegionId()).build()).getData();
        OSSYunJiSpeechFolderEnum folder = OSSYunJiSpeechFolderEnum.getFolder(dto.getFolder());
        //判断文件是否存在
        Assert.check(!OSSClient.Builder(OSSBucketEnum.YJ_SPEECH_HK, providerVO.getOss()).exist(folder, dto.getKey(), true), "该文件不存在，请检查文件是否已经上传成功。");

        //保存转写记录
        TransAsyncDocTask task = transAsyncDocTaskService.createTask(dto, device.getRegionId());

        /**
         * 账户余额操作
         */

        //调用异步线程，发起异步转写
        transAsyncDocTaskService.transferAndUpload(dto.getFilePath(), folder, dto, device, task);

        JSONObject jsonObject = new JSONObject();
        jsonObject.put("taskNo", task.getTaskNo());
        return ResponseWrap.instance().ok(jsonObject);

    }

    /**
     * 翻译结果列表
     *
     * @param dto
     * @return
     */
    @ApiOperation("获取翻译结果列表")
    @PostMapping("getTaskList")
    public ResponseWrap getTaskList(@RequestBody TransAsyncDocTask dto) {
        return ResponseWrap.instance().ok(transAsyncDocSubTaskService.getTaskList(dto.getTaskNo()));
    }

    /**
     * 获取翻译文档列表
     *
     * @return
     */
    @ApiOperation("获取翻译文档列表")
    @PostMapping("getPage")
    public ResponseWrap<PageVo<TransAsyncDocTask>> getPage(@Validated @RequestBody CreateAsyncDocTaskPageDTO pageDTO) {
        return transAsyncDocTaskService.pageList(pageDTO);
    }

    /**
     * 删除翻译结果文档
     *
     * @return
     */
    @ApiOperation("获取翻译文档列表")
    @PostMapping("del")
    public ResponseWrap del(@Validated @RequestBody TransAsyncDocTask task) {
        return ResponseWrap.instance().ok(transAsyncDocTaskService.update(Wrappers.<TransAsyncDocTask>lambdaUpdate()
                .eq(TransAsyncDocTask::getTaskNo, task.getTaskNo())
                .set(TransAsyncDocTask::getIsDel, true)
        ));
    }

    /**
     * 修改翻译文档名
     *
     * @return
     */
    @ApiOperation("修改翻译文档名")
    @PostMapping("updateName")
    public ResponseWrap updateName(@Validated @RequestBody TransAsyncDocTask task) {
        return ResponseWrap.instance().ok(transAsyncDocTaskService.update(Wrappers.<TransAsyncDocTask>lambdaUpdate()
                .eq(TransAsyncDocTask::getTaskNo, task.getTaskNo())
                .set(TransAsyncDocTask::getFileName, task.getFileName())
        ));
    }
}
