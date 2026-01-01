package cn.acheng1314.trans.service.impl;

import acheng1314.cn.exceptions.BusinessException;
import acheng1314.cn.exceptions.ValidFailedException;
import acheng1314.cn.util.Assert;
import acheng1314.cn.util.SnowFlake;
import acheng1314.cn.util.okhttp.utils.FileUtil;
import cn.acheng1314.aliyun.OSSClient;
import cn.acheng1314.aliyun.enums.OSSBucketEnum;
import cn.acheng1314.aliyun.enums.OSSYunJiSpeechFolderEnum;
import cn.acheng1314.aliyun.model.OSSUrlGetRequestParams;
import cn.acheng1314.device.constant.FileTypeEnum;
import cn.acheng1314.device.constant.SkydriveTypeEnum;
import cn.acheng1314.device.dto.*;
import cn.acheng1314.device.dto.voice.ReFoundVoiceBalanceDTO;
import cn.acheng1314.device.entity.*;
import cn.acheng1314.device.enums.AppSystemCodeEnum;
import cn.acheng1314.device.enums.DeviceCloudFileTypeEnum;
import cn.acheng1314.device.enums.DeviceCloudFolderEnum;
import cn.acheng1314.device.feign.*;
import cn.acheng1314.region.dto.GetRegionDTO;
import cn.acheng1314.region.feign.RemoteProviderApi;
import cn.acheng1314.region.vo.ServiceProviderVO;
import cn.acheng1314.trans.cache.ChannelCache;
import cn.acheng1314.trans.cache.VipConfigCache;
import cn.acheng1314.trans.dto.*;
import cn.acheng1314.trans.entity.TransAsyncSubTask;
import cn.acheng1314.trans.entity.TransAsyncTask;
import cn.acheng1314.trans.entity.TransCloudFile;
import cn.acheng1314.trans.entity.TransLang;
import cn.acheng1314.trans.enums.*;
import cn.acheng1314.trans.mapper.TransAsyncTaskMapper;
import cn.acheng1314.trans.service.ITransAsyncSubTaskService;
import cn.acheng1314.trans.service.ITransAsyncTaskService;
import cn.acheng1314.trans.service.ITransCloudFileService;
import cn.acheng1314.trans.service.ITransLangService;
import cn.acheng1314.trans.translation.transfer.AsyncTransfer;
import cn.acheng1314.trans.vo.*;
import cn.acheng1314.user.feign.RemoteUserWalletInfoApi;
import cn.hutool.core.date.DateUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.houbb.heaven.util.util.CollectionUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.dom4j.Document;
import org.dom4j.DocumentHelper;
import org.dom4j.Element;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cglib.beans.BeanMap;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.ByteArrayInputStream;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @Title: 异步转写数据层服务类
 * @Author: X-TAN
 * @Date: 2020/6/6 3:33
 */
@Slf4j
@Service
public class TransAsyncTaskServiceImpl extends ServiceImpl<TransAsyncTaskMapper, TransAsyncTask> implements ITransAsyncTaskService {

    @Autowired
    private ITransAsyncSubTaskService transAsyncSubTaskService;

    @Autowired
    private RemoteProviderApi remoteProviderApi;

    @Autowired
    private RemoteBalanceApi remoteBalanceApi;

    @Autowired
    private RemoteSkydriveApi remoteSkydriveApi;

    @Autowired
    private RemoteVoiceApi remoteVoiceApi;

    @Autowired
    private ChannelCache channelCache;

    @Autowired
    private ITransLangService transLangService;

    @Autowired
    private ITransCloudFileService transCloudFileService;

    @Autowired
    private AsyncTransfer asyncTransfer;

    @Autowired
    private RemoteDeviceTypeApi remoteDeviceTypeApi;

    @Autowired
    private VipConfigCache vipConfigCache;

    @Autowired
    private RemoteUserWalletInfoApi remoteUserWalletInfoApi;

    @Autowired
    private RemoteDeviceCloudFolderApi remoteDeviceCloudFolderApi;

    @Autowired
    private RemoteDeviceCloudFileApi remoteDeviceCloudFileApi;

    @Autowired
    private RemoteCloudManagerDeviceApi remoteCloudManagerDeviceApi;

    @Autowired
    private RemoteDeviceApi remoteDeviceApi;

    /**
     * 一个时分秒时间周期
     */
    private static final BigDecimal ONE_TIME = BigDecimal.valueOf(60);

    private static final int PAGE_SIZE = 20;

    @Override
    public void updateStatus(String taskNo, String msg, AsyncTransferStatusEnum statusEnum) {
        //如果状态是完成状态，或者数据库状态值与传入状态值相等则不进行更新
        Optional.ofNullable(getById(taskNo))
                .filter(task -> !task.getStatus().equals(AsyncTransferStatusEnum.FINISH.getStatus()))
                .filter(task -> !task.getStatus().equals(statusEnum.getStatus()))
                .ifPresent(task -> update(Wrappers.<TransAsyncTask>lambdaUpdate()
                                .set(TransAsyncTask::getStatus, statusEnum.getStatus())
                                .set(TransAsyncTask::getMsg, StringUtils.isNotBlank(msg) ? msg : statusEnum.getDesc())
                                .set(TransAsyncTask::getUpdateTime, LocalDateTime.now())
                                .eq(TransAsyncTask::getTaskNo, taskNo)
                        )
                );
    }

    @Async
    @Override
    public void delFile(String taskNo) {
        TransAsyncTask task = getById(taskNo);
        TransCloudFile voiceFile = transCloudFileService.getById(task.getFileId());
        ServiceProviderVO serviceProviderVO = remoteProviderApi.getProviderByRegionId(GetRegionDTO.builder().regionId(task.getRegionId()).build()).getData();
        List<TransAsyncSubTask> list = transAsyncSubTaskService.list(Wrappers.<TransAsyncSubTask>lambdaQuery()
                .eq(TransAsyncSubTask::getTaskNo, taskNo)
                .eq(TransAsyncSubTask::getStatus, TranslateStatusEnum.SUCCESS.name())
                .eq(TransAsyncSubTask::getIsDel, Boolean.FALSE)
        );

        String userId = null;

        CloudManagerMatchUserDTO data = remoteCloudManagerDeviceApi.getByDevice(task.getDeviceTag()).getData();
        if (null != data) {
            userId = data.getUserId();
        }

        try {
            OSSClient ossClient = OSSClient.Builder(OSSBucketEnum.YJ_SPEECH_HK, serviceProviderVO.getOss());
            //删除所有转写文本文件
            List<String> xmlFileIds = list.stream().map(TransAsyncSubTask::getFileId).collect(Collectors.toList());
            if (CollectionUtil.isNotEmpty(xmlFileIds)) {
                Collection<TransCloudFile> transCloudFiles = transCloudFileService.listByIds(xmlFileIds);
                transCloudFiles.forEach(item -> {
                    ossClient.delete(OSSYunJiSpeechFolderEnum.getFolder(item.getOssFolder()), item.getOssKey());
                    //返还网盘空间余额
//                remoteSkydriveApi.reFound(ReFoundSkydriveBalanceDTO.builder()
//                        .deviceTag(item.getDeviceTag())
//                        .type(item.getSkyDriveType())
//                        .regionId(item.getRegionId())
//                        .fileSize(item.getFileSize())
//                        .build());
                    //删除所有xml云文件
                    transCloudFileService.removeByIds(xmlFileIds);
                });
            }

            //如果存在云音频文件，则删除转写提供的云音频文件
            if (null != voiceFile) {
                if (ossClient.exist(OSSYunJiSpeechFolderEnum.getFolder(voiceFile.getOssFolder()), voiceFile.getOssKey())) {
                    ossClient.delete(OSSYunJiSpeechFolderEnum.getFolder(voiceFile.getOssFolder()), voiceFile.getOssKey());
                }
                transCloudFileService.removeById(task.getFileId());
                //返还网盘空间余额
//                remoteSkydriveApi.reFound(ReFoundSkydriveBalanceDTO.builder()
//                        .deviceTag(voiceFile.getDeviceTag())
//                        .type(voiceFile.getSkyDriveType())
//                        .regionId(voiceFile.getRegionId())
//                        .fileSize(voiceFile.getFileSize())
//                        .build());
            }

            ossClient.shutDown();
        } catch (Exception e) {
            log.error("删除转写文件发生错误：", e);
        }
        String cloudFolderId = task.getCloudFolderId();
        if (StringUtils.isNotBlank(cloudFolderId)) {
            //删除云文件
            remoteDeviceCloudFileApi.delFolder(DeviceCloudFileFolderDTO.builder()
                    .folderId(task.getCloudFolderId())
                    .userId(userId)
                    .build());
        }
        //修改记录为删除
        this.update(Wrappers.<TransAsyncTask>lambdaUpdate()
                .set(TransAsyncTask::getIsDel, Boolean.TRUE)
                .eq(TransAsyncTask::getTaskNo, taskNo)
        );
        transAsyncSubTaskService.update(Wrappers.<TransAsyncSubTask>lambdaUpdate()
                .set(TransAsyncSubTask::getIsDel, Boolean.TRUE)
                .eq(TransAsyncSubTask::getTaskNo, taskNo)
        );
    }

    @Override
    public void checkBalance(String deviceTag, Integer regionId, BigDecimal time, BigDecimal fileSize) {
//        /**
//         * 校验语音时长余额（余额不足，不允通过）
//         */
//        DeviceVoiceBalance deviceVoiceBalance = remoteBalanceApi.queryByTagAndChannel(GetVoiceBalanceDTO.builder()
//                .deviceTag(deviceTag)
//                .regionId(regionId)
//                .build()).getData();
//        log.info("创建异步转写任务 -> 校验用户转写语音时长：{}", JSON.toJSONString(deviceVoiceBalance));
//        Assert.isNull(deviceVoiceBalance, "语音时长不足，请先充值余额。");
//        Assert.check(deviceVoiceBalance.getAvailableTime().compareTo(time) < 0, "语音时长余额不足以支撑此次转写任务。请充值语音时长余额，稍后再试。");
//        Assert.check(!vipConfigCache.checkTimes(deviceTag, AppSystemCodeEnum.DOC.name()),"余额不足以支撑此次转写任务");
    }


    @Override
    public void consume(TransAsyncTask task) {
//        String langNameZh = transLangService.getBaseMapper().selectById(task.getLangId()).getLangNameZh();
//        //语音时长消费
//        remoteVoiceApi.consume(ReduceVoiceBalanceDTO.builder()
//                .deviceTag(task.getDeviceTag())
//                .fromName(langNameZh)
//                .toName(langNameZh)
//                .voiceTime(task.getTime())
//                .regionId(task.getRegionId())
//                .fileName(task.getFileName())
//                .build()
//        );


//        remoteUserWalletInfoApi.consume(UserWalletConsumeDTO.builder()
//                .amount()
//                .orderNo("")
//                .systemCode(AppSystemCodeEnum.DOC)
//                .userId(1)
//                .build());
    }

    private void refundVoiceTime(TransAsyncTask task) {
        remoteVoiceApi.reFound(ReFoundVoiceBalanceDTO.builder()
                .deviceTag(task.getDeviceTag())
                .voiceTime(task.getTime())
                .regionId(task.getRegionId())
                .build());
    }

    @Override
    public JSONObject txtList(AsyncSubTaskPageDTO dto) {
        TransAsyncTask transAsyncTask = getById(dto.getTaskNo());
        Assert.isNull(transAsyncTask, "转写编号不正确。");
        //转写成功才查询文本内容
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("task", convertTaskPageVo(transAsyncTask));
        IPage<TransAsyncSubTaskPageVO> convert = transAsyncSubTaskService.page(new Page<>(dto.getPageNum(), dto.getPageSize()),
                Wrappers.<TransAsyncSubTask>lambdaQuery()
                        .eq(TransAsyncSubTask::getTaskNo, dto.getTaskNo())
                        .eq(TransAsyncSubTask::getIsDel, Boolean.FALSE)
                        .eq(TransAsyncSubTask::getIsTransferTxt, Boolean.FALSE)
                        .orderByDesc(TransAsyncSubTask::getCreateTime))
                .convert(item -> {
                    if (null != item) {
                        TransAsyncSubTaskPageVO pageVO = new TransAsyncSubTaskPageVO();
                        pageVO.setId(item.getId());
                        if (StringUtils.isNotBlank(item.getCloudFolderId())) {
                            DeviceCloudFile cloudFile = remoteDeviceCloudFileApi.getByFolderId(item.getCloudFolderId()).getData();
                            if (null != cloudFile) {
                                pageVO.setTxtOssUrl(cloudFile.getTextUrl());
                                pageVO.setFileName(cloudFile.getNickName());
                                pageVO.setLanguageId(cloudFile.getToId());
                                pageVO.setFileSize(FileUtil.addCompanyToString(cloudFile.getSize()));
                            } else {
                                pageVO.setFileName(transAsyncTask.getFileName());
                                pageVO.setLanguageId(transAsyncTask.getLangId());
                            }
                        } else {
                            TransCloudFile file = transCloudFileService.getById(item.getFileId());
                            if (null != file) {
                                pageVO.setTxtOssUrl(file.getOssUrl());
                                pageVO.setFileName(file.getFileName());
                                pageVO.setLanguageId(file.getLangId());
                                pageVO.setFileSize(FileUtil.addCompanyToString(file.getFileSize()));
                            } else {
                                pageVO.setFileName(transAsyncTask.getFileName());
                                pageVO.setLanguageId(transAsyncTask.getLangId());
                            }
                        }
                        pageVO.setSourceLangId(item.getSourceLangId());
                        pageVO.setCreateTime(item.getCreateTime());
                        pageVO.setStatus(item.getStatus());
                        pageVO.setStatusDesc(item.getMsg());
                        pageVO.setUpdateTime(item.getUpdateTime());
                        pageVO.setIsTransferTxt(item.getIsTransferTxt());
                        return pageVO;
                    }
                    return null;
                });
        TransAsyncSubTask sourceTxt = transAsyncSubTaskService.getOne(Wrappers.<TransAsyncSubTask>lambdaQuery()
                .eq(TransAsyncSubTask::getTaskNo, dto.getTaskNo())
                .eq(TransAsyncSubTask::getIsTransferTxt, Boolean.TRUE)
                .eq(TransAsyncSubTask::getIsDel, Boolean.FALSE));
        TransAsyncSubTaskPageVO pageVO = new TransAsyncSubTaskPageVO();
        if (null != sourceTxt) {
            TransCloudFile file = transCloudFileService.getById(sourceTxt.getFileId());
            pageVO.setId(sourceTxt.getId());
            if (null != file) {
                pageVO.setTxtOssUrl(file.getOssUrl());
                pageVO.setFileName(file.getFileName());
                pageVO.setLanguageId(file.getLangId());
                pageVO.setFileSize(FileUtil.addCompanyToString(file.getFileSize()));
                pageVO.setSourceLangId(sourceTxt.getSourceLangId());
                pageVO.setCreateTime(sourceTxt.getCreateTime());
                pageVO.setStatus(sourceTxt.getStatus());
                pageVO.setStatusDesc(sourceTxt.getMsg());
                pageVO.setUpdateTime(sourceTxt.getUpdateTime());
                pageVO.setIsTransferTxt(sourceTxt.getIsTransferTxt());
            } else {
                pageVO.setFileName(transAsyncTask.getFileName().substring(0, transAsyncTask.getFileName().indexOf(".")).concat(".txt"));
                pageVO.setLanguageId(transAsyncTask.getLangId());
            }
        }

        jsonObject.put("txtPage", convert);
        jsonObject.put("sourceTxt", pageVO);
        return jsonObject;
    }

    @Override
    public IPage<AsyncTaskVoiceUseRecordPageVO> voiceUseRecord(AsyncTaskUseRecordPageDTO dto) {
        return page(
                new Page<>(dto.getPageNum(), dto.getPageSize()),
                Wrappers.<TransAsyncTask>lambdaQuery()
                        .eq(TransAsyncTask::getDeviceTag, dto.getDeviceTag())
                        .eq(TransAsyncTask::getStatus, AsyncTransferStatusEnum.FINISH.getStatus())
                        .orderByDesc(TransAsyncTask::getCreateTime))
                .convert(item -> {
                    AsyncTaskVoiceUseRecordPageVO taskVO = new AsyncTaskVoiceUseRecordPageVO();
                    taskVO.setCreateTime(item.getCreateTime());
                    taskVO.setDeviceTag(item.getDeviceTag());
                    taskVO.setStatusDesc(item.getMsg());
                    taskVO.setFileName(item.getFileName());
                    taskVO.setLanguageId(item.getLangId());
                    //转换单位为分钟
                    taskVO.setTime(item.getTime().divide(ONE_TIME, 0, BigDecimal.ROUND_HALF_UP));
                    return taskVO;
                });
    }

    @Override
    public IPage<AsyncTaskSkyDriveUseRecordTaskPageVO> skyDriveUseRecord(AsyncTaskUseRecordPageDTO dto) {
        return page(new Page<>(dto.getPageNum(), dto.getPageSize()),
                Wrappers.<TransAsyncTask>lambdaQuery()
                        .eq(TransAsyncTask::getDeviceTag, dto.getDeviceTag())
                        .eq(TransAsyncTask::getStatus, AsyncTransferStatusEnum.FINISH.getStatus())
                        .orderByDesc(TransAsyncTask::getCreateTime))
                .convert(task -> {
                    AsyncTaskSkyDriveUseRecordSubTaskPageVO subTaskPageVO = AsyncTaskSkyDriveUseRecordSubTaskPageVO
                            .convertAsyncTaskSkyDriveUseRecordPageVO(
                                    task.getFileName(),
                                    task.getFileSize(),
                                    task.getStatus().toString(),
                                    task.getLangId(),
                                    AsyncTransferStatusEnum.getEnum(task.getStatus()).getDesc(),
                                    task.getCreateTime(),
                                    null
                            );
                    AsyncTaskSkyDriveUseRecordTaskPageVO asyncTaskSkyDriveUseRecordTaskPageVO =
                            JSON.parseObject(JSON.toJSONString(subTaskPageVO), AsyncTaskSkyDriveUseRecordTaskPageVO.class);
                    asyncTaskSkyDriveUseRecordTaskPageVO.setDeviceTag(task.getDeviceTag());
                    asyncTaskSkyDriveUseRecordTaskPageVO.setTaskNo(task.getTaskNo());
                    asyncTaskSkyDriveUseRecordTaskPageVO.setStatus(task.getStatus());
                    return asyncTaskSkyDriveUseRecordTaskPageVO;
                });
    }

    @Override
    public TransAsyncTask createTask(CreateAsyncTaskDTO dto, TranslatorNameEnum translatorNameEnum, Integer regionId) {
        //保存异步转写任务记录入库
        TransAsyncTask transAsyncTask = TransAsyncTask.builder()
                .skyDriveType(SkydriveTypeEnum.LOCAL.getCode())
                .deviceTag(dto.getDeviceTag())
                .channelId(channelCache.getChannel(translatorNameEnum))
                .status(AsyncTransferStatusEnum.STARTED.getStatus())
                .msg(AsyncTransferStatusEnum.STARTED.getDesc())
                .regionId(regionId)
                .fileName(dto.getFileName())
                .fileSize(dto.getFileSize())
                .time(dto.getTime())
                .langId(dto.getLanguageId())
                .taskNo(SnowFlake.nextId() + "")
                .build();
        save(transAsyncTask);
        return transAsyncTask;
    }

    /**
     * 转换返回给前端的返回参数
     *
     * @param task
     * @return
     */
    private TransAsyncTaskPageVO convertTaskPageVo(TransAsyncTask task) {
        TransAsyncTaskPageVO taskPageVO = new TransAsyncTaskPageVO();
        AsyncTransferStatusEnum anEnum = AsyncTransferStatusEnum.getEnum(task.getStatus());
        taskPageVO.setStatus(AsyncTransferStatusEnum.UPLOADING.equals(anEnum) ? AsyncTransferStatusEnum.TRANSCRIBING.getStatus() : anEnum.getStatus());
        taskPageVO.setStatusDesc(AsyncTransferStatusEnum.UPLOADING.equals(anEnum) ? AsyncTransferStatusEnum.TRANSCRIBING.getDesc() : anEnum.getDesc());
        taskPageVO.setCreateTime(task.getCreateTime());
        taskPageVO.setUpdateTime(task.getUpdateTime());
        taskPageVO.setTaskNo(task.getTaskNo());
        taskPageVO.setVoiceOssUrl(StringUtils.isNotBlank(task.getFileId()) ? transCloudFileService.getById(task.getFileId()).getOssUrl() : null);
        taskPageVO.setLanguageId(task.getLangId());
        taskPageVO.setFileName(task.getFileName());
        return taskPageVO;
    }


    @Async
    public void transferAndUpload(String endpoint, OSSYunJiSpeechFolderEnum folderEnum, TranslatorNameEnum translatorName, CreateAsyncTaskDTO dto, Device device, TransAsyncTask task) throws Exception {
        try {
            //预生成子任务
            TransAsyncSubTask transAsyncSubTask = buildSubTask(null, task, null, TranslateStatusEnum.DOING);

            update(Wrappers.<TransAsyncTask>lambdaUpdate()
                    .set(TransAsyncTask::getStatus, AsyncTransferStatusEnum.TRANSCRIBING.getStatus())
                    .set(TransAsyncTask::getMsg, AsyncTransferStatusEnum.TRANSCRIBING.getDesc())
                    .eq(TransAsyncTask::getTaskNo, task.getTaskNo()));

            OSSClient ossClient = OSSClient.Builder(OSSBucketEnum.YJ_SPEECH_HK, endpoint);

            byte[] byteArray = ossClient.getByteArray(folderEnum, dto.getKey());

            List<AsyncTransferItemVO> transferItem = asyncTransfer.transfer(device.getTag(), dto.getLanguageId(), byteArray, translatorName, dto.getTime().doubleValue());
            log.info("文件转写完成,文件大小{}", transferItem.size());

            //创建xml文件
            int remainder = transferItem.size() % PAGE_SIZE;
            int page = transferItem.size() / PAGE_SIZE;
//            Document document = DocumentHelper.createDocument();
//            Element data = document.addElement("trans");
//            page = remainder != 0 ? page + 1 : page;
//            for (int i = 1; i <= page; i++) {
//                Element trans = data.addElement("data");
//                trans.setAttributeValue("page", i + "");
//                int startIndex = (i - 1) * PAGE_SIZE;
//                int endIndex = (Math.min(i * PAGE_SIZE, transferItem.size()));
//                //将分页结果写入xml
//                transferItem.subList(startIndex, endIndex).forEach(itemVO -> setElement(trans.addElement("bean"), BeanMap.create(itemVO)));
//            }
            Document document = DocumentHelper.createDocument();
            Element root = document.addElement("dataList");
            page = remainder != 0 ? page + 1 : page;
            for (int i = 1; i <= page; i++) {
                Element action = root.addElement("action");
                action.addAttribute("page", i + "");
                Element array = action.addElement("array");
                int startIndex = (i - 1) * PAGE_SIZE;
                int endIndex = (Math.min(i * PAGE_SIZE, transferItem.size()));
                transferItem.subList(startIndex, endIndex).forEach(itemVO -> array.addElement("data").addText(JSONObject.toJSONString(itemVO)));
            }
            TransCloudFile transCloudFile = uploadFile(device, task, document, dto, transAsyncSubTask);

            task.setStatus(AsyncTransferStatusEnum.FINISH.getStatus());
            task.setMsg("转写完成");

            if (Objects.equals(dto.getFileId(), null)) {
                ossClient.delete(folderEnum, dto.getKey()).shutDown();
            }
        } catch (Exception | UnsatisfiedLinkError e) {
            log.error("-----异步转写失败,e:{}", e.getMessage());
            updateStatus(task.getTaskNo(), AsyncTransferStatusEnum.FAILED.getDesc(), AsyncTransferStatusEnum.FAILED);
            transAsyncSubTaskService.update(Wrappers.<TransAsyncSubTask>lambdaUpdate()
                    .eq(TransAsyncSubTask::getTaskNo, task.getTaskNo())
                    .set(TransAsyncSubTask::getMsg, TranslateStatusEnum.FAIL.getDesc())
                    .set(TransAsyncSubTask::getStatus, TranslateStatusEnum.FAIL.name()));
            refundVoiceTime(task);
            throw e;
        }
    }

    @Override
    @Async
    public void reTransfer(String endpoint, OSSYunJiSpeechFolderEnum folderEnum, TranslatorNameEnum translatorName, CreateAsyncTaskDTO dto, Device device, TransAsyncTask task) throws Exception {

        CloudManagerMatchUserDTO userDTO = remoteCloudManagerDeviceApi.getByDevice(device.getTag()).getData();

        String userId = null;
        if (null != userDTO) {
            userId = userDTO.getUserId();
        }
        OSSClient ossClient = OSSClient.Builder(OSSBucketEnum.YJ_SPEECH_HK, endpoint);
        String url = ossClient.url(OSSUrlGetRequestParams.builder()
                .folder(OSSYunJiSpeechFolderEnum.getFolder(dto.getFolder()))
                .key(dto.getKey())
                .shutDown(Boolean.TRUE)
                .build());

        TransAsyncSubTask subTask = transAsyncSubTaskService.getOne(Wrappers.<TransAsyncSubTask>lambdaQuery()
                .eq(TransAsyncSubTask::getTaskNo, task.getTaskNo())
                .eq(TransAsyncSubTask::getIsTransferTxt, Boolean.TRUE));
        if (null != subTask) {
            //删除源文件
            transCloudFileService.removeById(subTask.getFileId());
            transAsyncSubTaskService.remove(Wrappers.<TransAsyncSubTask>lambdaQuery().eq(TransAsyncSubTask::getTaskNo, task.getTaskNo()));
        }
        remoteDeviceCloudFileApi.delFolder(DeviceCloudFileFolderDTO.builder()
                .userId(userId)
                .folderId(task.getCloudFolderId()).build());

        //如果有云文件id，则更新目录
        if (StringUtils.isNotBlank(task.getCloudFolderId())) {
            DeviceCloudFolder voiceCloudFolder = remoteDeviceCloudFileApi.sync(DeviceCloudFileInvokeDTO.builder()
                    .taskNo(dto.getTaskNo())
                    .classify(FileTypeEnum.VOICE.name())
                    .userId(userId)
                    .resource(dto.getResource())
                    .asyncType(TransAsyncFileTypeEnum.VOICE.name())
                    .asyncFolder(dto.getFolder())
                    .asyncFileKey(dto.getKey())
                    .voiceUrl(url)
                    .size(dto.getFileSize())
                    .time(dto.getTime())
                    .fromId(dto.getLanguageId())
                    .name(dto.getFileName())
                    .nickName(dto.getFileName())
                    .deviceTag(dto.getDeviceTag())
                    .resource(dto.getResource())
                    .businessType(AppSystemCodeEnum.TRANS_RECORD.name())
                    .build()).getData();
            task.setCloudFolderId(voiceCloudFolder.getParentId());
            updateById(task);
        }
        //重新转写
        transferAndUpload(endpoint, folderEnum, translatorName, dto, device, task);
    }

    @Override
    public void rename(AsyncTaskUpdateFileNameDTO dto) {
        DeviceCloudFileRenameDTO renameDTO = new DeviceCloudFileRenameDTO();
        DeviceCloudFolderQueryDTO folderQueryDTO = new DeviceCloudFolderQueryDTO();
        DeviceCloudFolder data;
        switch (dto.getType()) {
            case "voice":
                TransAsyncTask task = getById(dto.getId());
                task.setFileName(dto.getFileName());
                updateById(task);
                if (task.getCloudFolderId() == null) {
                    return;
                }
                folderQueryDTO.setFolderId(task.getCloudFolderId());
                data = remoteDeviceCloudFolderApi.getByFolderId(folderQueryDTO).getData();
                if (null == data) return;
                DeviceCloudFileRenameByFolderDTO folderDTO = new DeviceCloudFileRenameByFolderDTO();
                folderDTO.setFolderId(task.getCloudFolderId());
                folderDTO.setName(dto.getFileName());
                folderDTO.setUserId(data.getUserId());
                remoteDeviceCloudFileApi.renameByFolder(folderDTO);
                break;
            case "xml":
                TransAsyncSubTask subTask = transAsyncSubTaskService.getById(dto.getId());
                if (null == subTask) {
                    return;
                }
                transCloudFileService.update(Wrappers.<TransCloudFile>lambdaUpdate()
                        .set(TransCloudFile::getFileName, dto.getFileName())
                        .eq(TransCloudFile::getFileId, subTask.getFileId()));

                if (subTask.getCloudFolderId() == null) {
                    return;
                }

                folderQueryDTO.setFolderId(subTask.getCloudFolderId());
                data = remoteDeviceCloudFolderApi.getByFolderId(folderQueryDTO).getData();
                if (null == data) return;
                renameDTO.setFileId(data.getFileId());
                renameDTO.setName(dto.getFileName());
                renameDTO.setUserId(data.getUserId());
                remoteDeviceCloudFileApi.rename(renameDTO);
                break;
        }
    }

    @Override
    @Transactional
    public DeviceCloudFolder syncFile(TransCloudFileDTO dto) {

        TransAsyncTask transAsyncTask = this.getById(dto.getTaskNo());
        if (null == transAsyncTask) {
            throw new ValidFailedException("转写任务不存在");
        }

        CloudManagerMatchUserDTO userDTO = remoteCloudManagerDeviceApi.getByDevice(dto.getDeviceTag()).getData();
        String userId = null;
        if (userDTO != null) {
            userId = userDTO.getUserId();
        }

        Device device = remoteDeviceApi.getDeviceByTag(GetDeviceByTagDTO.builder().deviceTag(dto.getDeviceTag()).build()).getData();

        ServiceProviderVO providerVO = remoteProviderApi.getProviderByRegionId(GetRegionDTO.builder().regionId(device.getRegionId()).build()).getData();
        //判断文件是否存在
        Assert.check(!OSSClient.Builder(OSSBucketEnum.YJ_SPEECH_HK, providerVO.getOss()).exist(OSSYunJiSpeechFolderEnum.getFolder(dto.getFolder()), dto.getKey(), true), "该文件不存在，请检查文件是否已经上传成功。");
        OSSClient ossClient = OSSClient.Builder(OSSBucketEnum.YJ_SPEECH_HK, providerVO.getOss());
        String url = ossClient.url(OSSUrlGetRequestParams.builder()
                .folder(OSSYunJiSpeechFolderEnum.getFolder(dto.getFolder()))
                .key(dto.getKey())
                .shutDown(Boolean.TRUE)
                .build());

        //保存音频文件
        DeviceCloudFolder voiceCloudFolder = remoteDeviceCloudFileApi.sync(DeviceCloudFileInvokeDTO.builder()
                .taskNo(dto.getTaskNo())
                .classify(FileTypeEnum.VOICE.name())
                .userId(userId)
                .resource(dto.getResource())
                .asyncType(TransAsyncFileTypeEnum.VOICE.name())
                .asyncFolder(dto.getFolder())
                .asyncFileKey(dto.getKey())
                .voiceUrl(url)
                .size(dto.getFileSize())
                .time(dto.getTime())
                .fromId(dto.getLanguageId())
                .name(dto.getFileName())
                .nickName(dto.getFileName())
                .deviceTag(dto.getDeviceTag())
                .resource(dto.getResource())
                .businessType(AppSystemCodeEnum.TRANS_RECORD.name())
                .build()).getData();

        transAsyncTask.setCloudFolderId(voiceCloudFolder.getParentId());
        updateById(transAsyncTask);

        //查询子文本任务
        List<TransAsyncSubTask> asyncSubTasks = transAsyncSubTaskService.list(Wrappers.<TransAsyncSubTask>lambdaQuery().eq(TransAsyncSubTask::getTaskNo, dto.getTaskNo()));
        if (CollectionUtil.isEmpty(asyncSubTasks)) {
            return voiceCloudFolder;
        }

        List<String> transferTxt = asyncSubTasks.stream().filter(TransAsyncSubTask::getIsTransferTxt).map(TransAsyncSubTask::getFileId).collect(Collectors.toList());

        if (CollectionUtil.isEmpty(transferTxt)) {
            return voiceCloudFolder;
        }

        if (transferTxt.size() > 1) {
            throw new BusinessException("源文件数量不正确");
        }

        //获取子文本文件id
        List<String> fileIds = asyncSubTasks.stream().map(TransAsyncSubTask::getFileId).collect(Collectors.toList());

        List<TransCloudFile> cloudFiles = transCloudFileService.list(Wrappers.<TransCloudFile>lambdaQuery().in(CollectionUtil.isNotEmpty(fileIds), TransCloudFile::getFileId, fileIds));

        if (CollectionUtil.isEmpty(cloudFiles)) {
            return voiceCloudFolder;
        }

        List<DeviceCloudFile> deviceCloudFiles = new ArrayList<>();
        List<DeviceCloudFolder> deviceCloudFolders = new ArrayList<>();
        DeviceCloudFile file;
        DeviceCloudFolder folder;
        for (TransCloudFile cloudFile : cloudFiles) {
            file = new DeviceCloudFile();
            file.setFileId(SnowFlake.nextId() + "");
            file.setTaskNo(dto.getTaskNo());
            file.setBusinessType(AppSystemCodeEnum.TRANS_RECORD.name());
            file.setDeviceTag(dto.getDeviceTag());
            //判断是否为源文件
            if (transferTxt.get(0).equals(cloudFile.getFileId())) {
                file.setAsyncType(TransAsyncFileTypeEnum.SOURCE_FILE.name());
            } else {
                file.setAsyncType(TransAsyncFileTypeEnum.SUB_FILE.name());
            }
            file.setFileType(DeviceCloudFileTypeEnum.OTHER.name());
            file.setTextUrl(cloudFile.getOssUrl());
            file.setFromId(transAsyncTask.getLangId());
            file.setToId(cloudFile.getLangId());
            file.setSize(cloudFile.getFileSize());
            file.setTime(transAsyncTask.getTime());
            file.setName(cloudFile.getFileName());
            file.setNickName(cloudFile.getFileName());
            file.setUserId(userId);
            file.setResource(dto.getResource());
            file.setRegionId(device.getRegionId());
            deviceCloudFiles.add(file);

            folder = new DeviceCloudFolder();
            folder.setSize(cloudFile.getFileSize());
            folder.setDeviceTag(dto.getDeviceTag());
            folder.setName(cloudFile.getFileName());
            folder.setNickName(cloudFile.getFileName());
            folder.setResource(dto.getResource());
            folder.setParentId(transAsyncTask.getCloudFolderId());
            folder.setUserId(userId);
            folder.setType(DeviceCloudFolderEnum.FILE.getCode());
            folder.setId(SnowFlake.nextId() + "");
            folder.setFileId(file.getFileId());
            folder.setParentId(voiceCloudFolder.getParentId());
            folder.setUserId(userId);
            folder.setRegionId(device.getRegionId());
            deviceCloudFolders.add(folder);

            for (TransAsyncSubTask asyncSubTask : asyncSubTasks) {
                if (asyncSubTask.getFileId().equals(cloudFile.getFileId())) {
                    asyncSubTask.setCloudFolderId(folder.getId());
                }
            }
        }

        remoteDeviceCloudFileApi.addBatch(DeviceCLoudFileBatchDTO.builder()
                .userId(userId)
                .files(deviceCloudFiles)
                .folders(deviceCloudFolders)
                .build());

        transAsyncSubTaskService.updateBatchById(asyncSubTasks);
        return voiceCloudFolder;
    }

    @Transactional
    TransCloudFile uploadFile(Device device, TransAsyncTask task, Document document, CreateAsyncTaskDTO dto, TransAsyncSubTask transAsyncSubTask) {
        //计算网盘大小
//        DeviceSkydriveBalance balance = remoteBalanceApi.queryByTagAndChannel(GetSkyDriveBalanceDTO.builder().deviceTag(device.getTag()).regionId(device.getRegionId()).type(SkydriveTypeEnum.LOCAL.getCode()).build()).getData();
//        BigDecimal availableSize = balance.getAvailableSize();
        ByteArrayInputStream inputStream = new ByteArrayInputStream(document.asXML().getBytes(StandardCharsets.UTF_8));
        BigDecimal fileSize = new BigDecimal(inputStream.available() % 1024 == 0 ? inputStream.available() % 1024 : inputStream.available() / 1024 + 1);

//        if (availableSize.subtract(fileSize).compareTo(BigDecimal.ZERO) < 0) {
//            updateStatus(task.getTaskNo(), "网盘余额不足", AsyncTransferStatusEnum.FAILED);
//            throw new ValidFailedException("网盘余额不足");
//        }

        CloudManagerMatchUserDTO userDTO = remoteCloudManagerDeviceApi.getByDevice(device.getTag()).getData();

        String userId = null;
        if (null != userDTO) {
            userId = userDTO.getUserId();
        }

        TransLang lang = transLangService.getById(dto.getLanguageId());
        //扣除网盘余额
        String fileName = SnowFlake.nextId() + "";
        DeviceType deviceType = remoteDeviceTypeApi.getDeviceTypeByTag(DoDeviceTypeDTO.builder().deviceTag(device.getTag()).build()).getData();

        //文件上传
        TransCloudFile transCloudFile = transCloudFileService.uploadFile(TransCloudFileUploadDTO.builder()
                .businessType(CloudFileBusinessTypeEnum.ASYNC_TRANSFER.name())
                .data(inputStream)
                .deviceTag(device.getTag())
                .deviceType(deviceType.getName())
                .fileName(DateUtil.now() + ".txt")
                .fileSize(fileSize)
                .fileType("xml")
                .langId(lang.getId().intValue())
                .ossFolder(OSSYunJiSpeechFolderEnum.ASYNC_TRANSFER_TEXT.getName())
                .ossKey(fileName + ".xml")
                .skyDriveType(SkydriveTypeEnum.LOCAL.getCode())
                .build());


        String folderId = null;
        DeviceCloudFolderQueryDTO folderQueryDTO = new DeviceCloudFolderQueryDTO();
        DeviceCloudFolder cloudFolder;
        //如果是前段传的文件id，则用文件id寻找目录
        if (StringUtils.isNotBlank(dto.getFileId())) {
            folderQueryDTO.setFileId(dto.getFileId());
            cloudFolder = remoteDeviceCloudFolderApi.getByFileId(folderQueryDTO).getData();
            remoteDeviceCloudFileApi.updateTaskNo(CloudFileUpdateTaskDTO.builder().fileId(dto.getFileId()).taskNo(task.getTaskNo()).build());
            log.info("异步转写更新云文件taskNo, fileId:{}, taskNo{}", dto.getFileId(), task.getTaskNo());
        } else {
            folderQueryDTO.setFolderId(task.getCloudFolderId());
            cloudFolder = remoteDeviceCloudFolderApi.getByFolderId(folderQueryDTO).getData();
        }

        DeviceCloudFolder deviceCloudFolder = null;
        if (null != cloudFolder) {
            if (StringUtils.isNotBlank(dto.getFileId())) {
                folderId = cloudFolder.getParentId();
            } else {
                folderId = cloudFolder.getId();
            }
            //保存xml文件至云盘
            deviceCloudFolder = remoteDeviceCloudFileApi.syncTransFile(DeviceCloudFileInvokeDTO.builder()
                    .businessType(AppSystemCodeEnum.TRANS_RECORD.name())
                    .deviceTag(dto.getDeviceTag())
                    .name(transCloudFile.getFileName())
                    .nickName(transCloudFile.getFileName())
                    .fromId(transCloudFile.getLangId())
                    .size(transCloudFile.getFileSize())
                    .time(transCloudFile.getTime())
                    .voiceUrl(transCloudFile.getOssUrl())
                    .asyncFileKey(transCloudFile.getOssKey())
                    .asyncFolder(transCloudFile.getOssFolder())
                    .asyncType(TransAsyncFileTypeEnum.SOURCE_FILE.name())
                    .classify(DeviceCloudFileTypeEnum.OTHER.name())
                    .folderId(folderId)
                    .userId(userId)
                    .resource(dto.getResource())
                    .taskNo(task.getTaskNo())
                    .build()).getData();
        }

        //保存云文件夹id
        update(Wrappers.<TransAsyncTask>lambdaUpdate()
                .set(StringUtils.isNotBlank(folderId), TransAsyncTask::getCloudFolderId, folderId)
                .set(TransAsyncTask::getStatus, AsyncTransferStatusEnum.FINISH.getStatus())
                .set(TransAsyncTask::getMsg, task.getMsg())
                .eq(TransAsyncTask::getTaskNo, task.getTaskNo()));

        if (null != deviceCloudFolder)
            transAsyncSubTask.setCloudFolderId(deviceCloudFolder.getId());

        TransAsyncSubTask asyncSubTask = buildSubTask(transAsyncSubTask, task, transCloudFile.getFileId(), TranslateStatusEnum.SUCCESS);
        //消费网盘
//        transAsyncSubTaskService.skyDriveConsume(SkydriveTypeEnum.LOCAL, fileSize, asyncSubTask, transCloudFile);
        return transCloudFile;
    }

    private static void setElement(Element element, BeanMap map) {
        map.forEach((key, value) -> element.addElement(key + "").addText(value + ""));
    }

    /**
     * 文本记录保存
     *
     * @param task
     * @return
     */
    private TransAsyncSubTask buildSubTask(TransAsyncSubTask transAsyncSubTask, TransAsyncTask task, String fileId, TranslateStatusEnum statusEnum) {
        if (null == transAsyncSubTask) {
            transAsyncSubTask = new TransAsyncSubTask();
            transAsyncSubTask.setId(SnowFlake.nextId() + "");
            transAsyncSubTask.setChannelId(task.getChannelId());
            transAsyncSubTask.setTaskNo(task.getTaskNo());
            transAsyncSubTask.setDeviceTag(task.getDeviceTag());
            transAsyncSubTask.setRegionId(task.getRegionId());
            transAsyncSubTask.setIsTransferTxt(Boolean.TRUE);
            transAsyncSubTask.setIsDel(Boolean.FALSE);
        }
        transAsyncSubTask.setFileId(fileId);
        transAsyncSubTask.setStatus(statusEnum.name());
        transAsyncSubTask.setMsg(statusEnum.getDesc());
        transAsyncSubTaskService.saveOrUpdate(transAsyncSubTask);
        return transAsyncSubTask;
    }
//
//    public static void main(String[] args) throws LineUnavailableException, IOException, UnsupportedAudioFileException {
////        String wavFilePath = "/Users/apple/Desktop/testOgg.ogg";
////        if (wavFilePath == null || wavFilePath.length() == 0) {
//////            return 0;
////        }
////        String bath = wavFilePath.split(":")[0];
////        Clip clip = AudioSystem.getClip();
////        AudioInputStream ais;
////        if ("http".equals(bath.toLowerCase()) || "https".equals(bath.toLowerCase())) {
////            ais = AudioSystem.getAudioInputStream(new URL(wavFilePath));
////        } else {
////            ais = AudioSystem.getAudioInputStream(new File(wavFilePath));
////        }
////        clip.open(ais);
////        int bufferSize = clip.getBufferSize();
////        AudioFormat format = clip.getFormat();
////
////        long microsecondLength = clip.getMicrosecondLength();
////        System.out.println("length"+microsecondLength);
////        System.out.println("size"+bufferSize);
////        System.out.println("format"+format.toString());
//    }
}
