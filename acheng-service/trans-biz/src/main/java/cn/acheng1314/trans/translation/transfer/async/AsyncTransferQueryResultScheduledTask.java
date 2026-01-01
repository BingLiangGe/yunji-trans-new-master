//package cn.acheng1314.trans.translation.transfer.async;
//
//import acheng1314.cn.util.SnowFlake;
//import acheng1314.cn.util.okhttp.utils.FileUtil;
//import cn.acheng1314.aliyun.OSSClient;
//import cn.acheng1314.aliyun.enums.OSSBucketEnum;
//import cn.acheng1314.aliyun.enums.OSSYunJiSpeechFolderEnum;
//import cn.acheng1314.aliyun.model.OSSUrlGetRequestParams;
//import cn.acheng1314.device.constant.SkydriveTypeEnum;
//import cn.acheng1314.device.dto.GetDeviceByTagDTO;
//import cn.acheng1314.device.entity.Device;
//import cn.acheng1314.device.feign.RemoteDeviceApi;
//import cn.acheng1314.pay.utils.StringUtils;
//import cn.acheng1314.region.dto.GetRegionDTO;
//import cn.acheng1314.region.feign.RemoteProviderApi;
//import cn.acheng1314.region.vo.ServiceProviderVO;
//import cn.acheng1314.trans.cache.ChannelCache;
//import cn.acheng1314.trans.entity.TransAsyncSubTask;
//import cn.acheng1314.trans.entity.TransAsyncTask;
//import cn.acheng1314.trans.entity.TransCloudFile;
//import cn.acheng1314.trans.enums.AsyncTransferStatusEnum;
//import cn.acheng1314.trans.enums.TranslateStatusEnum;
//import cn.acheng1314.trans.service.ITransAsyncSubTaskService;
//import cn.acheng1314.trans.service.ITransAsyncTaskService;
//import cn.acheng1314.trans.service.ITransCloudFileService;
//import cn.acheng1314.trans.service.ITransCloudFileService;
//import cn.acheng1314.trans.translation.Translator;
//import cn.acheng1314.trans.translation.common.model.async.QueryAsyncTaskResponseModel;
//import lombok.SneakyThrows;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.scheduling.annotation.Scheduled;
//import org.springframework.stereotype.Component;
//
//import java.io.ByteArrayInputStream;
//import java.math.BigDecimal;
//import java.nio.charset.StandardCharsets;
//import java.util.List;
//
///**
// * @Title: 查询转写状态
// * @Author: X-TAN
// * @Date: 2020/6/6 19:05
// */
//@Slf4j
//@Component
//public class AsyncTransferQueryResultScheduledTask {
//
//    @Autowired
//    private Translator translator;
//
//    @Autowired
//    private ITransAsyncTaskService transAsyncTaskService;
//
//    @Autowired
//    private ChannelCache channelCache;
//
//    @Autowired
//    private RemoteDeviceApi remoteDeviceApi;
//
//    @Autowired
//    private RemoteProviderApi remoteProviderApi;
//
//    @Autowired
//    private ITransAsyncSubTaskService transAsyncSubTaskService;
//
//    /**
//     * 查询转写状态
//     */
//    @Scheduled(cron = "0 0/1 * * * ?")
//    @SneakyThrows
//    public void execute() {
//        List<TransAsyncTask> transAsyncTasks = transAsyncTaskService.queryResultList();
//        for (TransAsyncTask task : transAsyncTasks) {
//            QueryAsyncTaskResponseModel response = translator.asyncTaskStatusAndResult(task.getTaskId(), channelCache.getChannel(task.getChannelId()));
//            //获取服务商提供的OSS地址
//            Device device = remoteDeviceApi.getDeviceByTag(GetDeviceByTagDTO.builder().deviceTag(task.getDeviceTag()).build()).getData();
//            ServiceProviderVO providerVO = remoteProviderApi.getProviderByRegionId(GetRegionDTO.builder().regionId(device.getRegionId()).build()).getData();
//            OSSClient ossClient = OSSClient.Builder(OSSBucketEnum.YJ_SPEECH_HK, providerVO.getOss());
//            if (Boolean.FALSE.equals(response.getSuccess()))
//                log.warn("【定时查询转写订单服务】-> 接口调用失败，原因为：{}", response.getMsg());
//            else {
//                //如果状态没有变化，则不做任何工作。
//                if (task.getStatus().equals(response.getStatus().getStatus())) {
//                    return;
//                }
//                //转写完成，如果没有返回结果。证明音频并没有存在语言声源，转写失败。
//                if (AsyncTransferStatusEnum.FINISH.equals(response.getStatus())) {
//                    if (StringUtils.isBlank(response.getContentText())) {
//                        //更新转写状态
//                        transAsyncTaskService.updateStatus(task.getTaskNo(), "该文件未识别到内容，请检查是否存在语言声源。", AsyncTransferStatusEnum.FAILED);
//                        return;
//                    }
//                    //获取ossKey
//                    String ossKey = SnowFlake.nextId() + ".txt";
//
//                    //将文本内容转换为流
//                    byte[] txtBytes = response.getContentText().getBytes(StandardCharsets.UTF_8);
//                    ByteArrayInputStream byteArrayInputStream = new ByteArrayInputStream(txtBytes);
//
//                    //上传文本流至oss
//                    ossClient.put(OSSYunJiSpeechFolderEnum.ASYNC_TRANSFER_TEXT, ossKey, byteArrayInputStream);
//
//                    //获取上传转写文本的OSS_URL
//                    String txtOssUrl = ossClient.url(OSSUrlGetRequestParams.builder()
//                            .folder(OSSYunJiSpeechFolderEnum.ASYNC_TRANSFER_TEXT)
//                            .key(ossKey)
//                            .build());
//                    BigDecimal fileSize = FileUtil.getEndCompany(FileUtil.BYTE_TO_KB(BigDecimal.valueOf(txtBytes.length)));
//
//                    //保存任务
//                    TransAsyncSubTask asyncSubTask = buildSubTask(
//                            ossKey
//                            , OSSYunJiSpeechFolderEnum.ASYNC_TRANSFER_TEXT.getName()
//                            , txtOssUrl
//                            , fileSize
//                            , task);
//                    /**
//                     * 转写成功减少网盘余额
//                     */
//                    transAsyncSubTaskService.skyDriveConsume(SkydriveTypeEnum.LOCAL, fileSize, asyncSubTask);
//                }
//            }
//            /**
//             * 失败返还语音时长
//             */
//            if (AsyncTransferStatusEnum.FAILED.equals(response.getStatus())) {
//                transAsyncTaskService.refundVoiceTime(task);
//            }
//            /**
//             * 删除转写的音频文件
//             */
//            ossClient.delete(OSSYunJiSpeechFolderEnum.getFolder(cloudFile.getOssFolder()), cloudFile.getOssKey()).shutDown();
//            //更新转写状态
//            transAsyncTaskService.updateStatus(task.getTaskNo(), response.getStatus().getDesc(), response.getStatus());
//        }
//    }
//
//    /**
//     * 文本记录保存
//     *
//     * @param ossKey
//     * @param folder
//     * @param ossUrl
//     * @param task
//     * @return
//     */
//    private TransAsyncSubTask buildSubTask(String ossKey, String folder, String ossUrl, BigDecimal fileSize, TransAsyncTask task) {
//        TransAsyncSubTask transAsyncSubTask = new TransAsyncSubTask();
//        transAsyncSubTask.setId(SnowFlake.nextId() + "");
//        transAsyncSubTask.setChannelId(task.getChannelId());
//        transAsyncSubTask.setTaskNo(task.getTaskNo());
//        transAsyncSubTask.setStatus(TranslateStatusEnum.SUCCESS.name());
//        transAsyncSubTask.setMsg(TranslateStatusEnum.SUCCESS.getDesc());
//        transAsyncSubTask.setTxtOssFolder(folder);
//        transAsyncSubTask.setTxtOssKey(ossKey);
//        transAsyncSubTask.setFileName(task.getFileName().split("\\.")[0].concat(".txt"));
//        transAsyncSubTask.setTxtOssUrl(ossUrl);
//        transAsyncSubTask.setFileSize(fileSize);
//        transAsyncSubTask.setTxtOssUrl(ossUrl);
//        transAsyncSubTask.setDeviceTag(task.getDeviceTag());
//        transAsyncSubTask.setRegionId(task.getRegionId());
//        transAsyncSubTask.setSkyDriveType(task.getSkyDriveType());
//        transAsyncSubTask.setLangId(task.getLangId());
//        transAsyncSubTask.setIsTransferTxt(Boolean.TRUE);
//        transAsyncSubTaskService.save(transAsyncSubTask);
//        return transAsyncSubTask;
//    }
//}
