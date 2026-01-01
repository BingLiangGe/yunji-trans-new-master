package cn.acheng1314.trans.service.impl;

import acheng1314.cn.exceptions.ValidFailedException;
import acheng1314.cn.util.SnowFlake;
import acheng1314.cn.util.okhttp.utils.ByteInputStream;
import acheng1314.cn.util.okhttp.utils.FileUtil;
import cn.acheng1314.aliyun.OSSClient;
import cn.acheng1314.aliyun.enums.OSSBucketEnum;
import cn.acheng1314.aliyun.enums.OSSYunJiSpeechFolderEnum;
import cn.acheng1314.aliyun.model.OSSUrlGetRequestParams;
import cn.acheng1314.device.constant.FileTypeEnum;
import cn.acheng1314.device.constant.SkydriveTypeEnum;
import cn.acheng1314.device.dto.CloudManagerMatchUserDTO;
import cn.acheng1314.device.dto.DeviceCloudFileInvokeDTO;
import cn.acheng1314.device.dto.DeviceCloudFolderQueryDTO;
import cn.acheng1314.device.dto.DeviceCloudFolderRenameDTO;
import cn.acheng1314.device.dto.skydrive.ReFoundSkydriveBalanceDTO;
import cn.acheng1314.device.dto.skydrive.ReduceSkydriveBalanceDTO;
import cn.acheng1314.device.entity.DeviceCloudFolder;
import cn.acheng1314.device.enums.AppSystemCodeEnum;
import cn.acheng1314.device.enums.DeviceCloudFileTypeEnum;
import cn.acheng1314.device.feign.RemoteCloudManagerDeviceApi;
import cn.acheng1314.device.feign.RemoteDeviceCloudFileApi;
import cn.acheng1314.device.feign.RemoteDeviceCloudFolderApi;
import cn.acheng1314.device.feign.RemoteSkydriveApi;
import cn.acheng1314.region.dto.GetRegionDTO;
import cn.acheng1314.region.feign.RemoteProviderApi;
import cn.acheng1314.region.vo.ServiceProviderVO;
import cn.acheng1314.trans.cache.ChannelCache;
import cn.acheng1314.trans.dto.AsyncTaskUseRecordSubTaskPageDTO;
import cn.acheng1314.trans.entity.TransAsyncSubTask;
import cn.acheng1314.trans.entity.TransAsyncTask;
import cn.acheng1314.trans.entity.TransCloudFile;
import cn.acheng1314.trans.enums.TransAsyncFileTypeEnum;
import cn.acheng1314.trans.enums.TranslateStatusEnum;
import cn.acheng1314.trans.enums.TranslationModeEnum;
import cn.acheng1314.trans.mapper.TransAsyncSubTaskMapper;
import cn.acheng1314.trans.service.ITransAsyncSubTaskService;
import cn.acheng1314.trans.service.ITransAsyncTaskService;
import cn.acheng1314.trans.service.ITransCloudFileService;
import cn.acheng1314.trans.service.ITransLangService;
import cn.acheng1314.trans.translation.Translator;
import cn.acheng1314.trans.translation.common.model.ChannelResponseModel;
import cn.acheng1314.trans.translation.common.model.basics.TranslateRequestModel;
import cn.acheng1314.trans.vo.AsyncTaskSkyDriveUseRecordSubTaskPageVO;
import cn.acheng1314.trans.vo.AsyncTransferItemVO;
import cn.acheng1314.trans.websoket.v2.component.BaseComponentV2;
import cn.acheng1314.trans.websoket.v2.component.TranslateComponentV2;
import cn.hutool.core.date.DateUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.houbb.heaven.util.lang.StringUtil;
import lombok.extern.slf4j.Slf4j;
import org.dom4j.*;
import org.dom4j.io.SAXReader;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.w3c.dom.Node;

import javax.xml.transform.*;
import javax.xml.transform.dom.DOMResult;
import javax.xml.transform.stream.StreamSource;
import java.io.ByteArrayInputStream;
import java.io.FileNotFoundException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Objects;


@Slf4j
@Service
public class TransAsyncSubTaskServiceImpl extends ServiceImpl<TransAsyncSubTaskMapper, TransAsyncSubTask> implements ITransAsyncSubTaskService {

    @Autowired
    private RemoteProviderApi remoteProviderApi;

    @Autowired
    private Translator translator;

    @Autowired
    private ChannelCache channelCache;

    @Autowired
    private RemoteSkydriveApi remoteSkydriveApi;

    @Autowired
    private ITransLangService transLangService;

    @Autowired
    private ITransCloudFileService transCloudFileService;

    @Autowired
    private BaseComponentV2 baseComponentV2;

    @Autowired
    private RemoteDeviceCloudFolderApi remoteDeviceCloudFolderApi;

    @Autowired
    private RemoteDeviceCloudFileApi remoteDeviceCloudFileApi;

    @Autowired
    private RemoteCloudManagerDeviceApi remoteCloudManagerDeviceApi;

    @Async
    @Override
    public void delFile(String id) {
        TransAsyncSubTask asyncSubTask = getById(id);
        ServiceProviderVO data = remoteProviderApi.getProviderByRegionId(GetRegionDTO.builder().regionId(asyncSubTask.getRegionId()).build()).getData();

        try {
            TransCloudFile file = transCloudFileService.getById(asyncSubTask.getFileId());
            if (null != file)
                OSSClient.Builder(OSSBucketEnum.YJ_SPEECH_HK, data.getOss()).delete(OSSYunJiSpeechFolderEnum.getFolder(file.getOssFolder()), file.getOssKey()).shutDown();

            if (Objects.equals(null, asyncSubTask.getCloudFolderId()))
                remoteDeviceCloudFolderApi.del(DeviceCloudFolderRenameDTO.builder().id(asyncSubTask.getCloudFolderId()).build());
//            //归还网盘余额
//            remoteSkydriveApi.reFound(ReFoundSkydriveBalanceDTO.builder()
//                    .deviceTag(file.getDeviceTag())
//                    .type(file.getSkyDriveType())
//                    .regionId(file.getRegionId())
//                    .fileSize(file.getFileSize())
//                    .build());
        } catch (Exception e) {
            log.error("删除文本文件出错", e);
        }
    }

    @Override
    public TransAsyncSubTask translateTask(TransAsyncSubTask sourcesTask, Integer targetLanguageId, String targetFileName) {
        String fileName = DateUtil.now();

        TransCloudFile sourceFile = transCloudFileService.getById(sourcesTask.getFileId());
        String[] split = targetFileName.split("\\.");
        TransAsyncSubTask targetTask = new TransAsyncSubTask();
        BeanUtils.copyProperties(sourcesTask, targetTask);
        targetTask.setId(SnowFlake.nextId() + "");
        targetTask.setStatus(TranslateStatusEnum.DOING.name());
        targetTask.setMsg(TranslateStatusEnum.DOING.getDesc());
        targetTask.setIsTransferTxt(Boolean.FALSE);
        targetTask.setUpdateTime(null);

        TransCloudFile file = new TransCloudFile();
        file.setFileId(SnowFlake.nextId() + "");
        file.setDeviceTag(sourcesTask.getDeviceTag());
        file.setFileSize(BigDecimal.ZERO);
        file.setFileName(fileName + ".txt");
        file.setRegionId(targetTask.getRegionId());
        file.setLangId(targetLanguageId);
        file.setOssKey(SnowFlake.nextId() + "." + split[1]);
        file.setOssUrl(null);
        file.setOssFolder(sourceFile.getOssFolder());
        file.setSkyDriveType(sourceFile.getSkyDriveType());
        file.setFileType(sourceFile.getFileType());
        file.setDeviceType(sourceFile.getDeviceType());
        file.setBusinessType(sourceFile.getBusinessType());
        transCloudFileService.save(file);
        targetTask.setFileId(file.getFileId());
        targetTask.setSourceLangId(sourceFile.getLangId());
        targetTask.setCloudFolderId(null);
        save(targetTask);
        return targetTask;
    }

    @Async
    @Override
    @Transactional
    public void translateTaskRun(TransAsyncSubTask sourcesTask, TransAsyncSubTask targetTask) {
        try {

            TransCloudFile sourceFile = transCloudFileService.getById(sourcesTask.getFileId());
            TransCloudFile targetFile = transCloudFileService.getById(targetTask.getFileId());
            OSSYunJiSpeechFolderEnum folder = OSSYunJiSpeechFolderEnum.getFolder(sourceFile.getOssFolder());
            ServiceProviderVO providerVO = remoteProviderApi.getProviderByRegionId(GetRegionDTO.builder().regionId(sourcesTask.getRegionId()).build()).getData();
            OSSClient ossClient = OSSClient.Builder(OSSBucketEnum.YJ_SPEECH_HK, providerVO.getOss());
            //获取源语言文本
            byte[] sourceByteArray = ossClient.getByteArray(folder, sourceFile.getOssKey());

            SAXReader reader = new SAXReader();

            Document document = reader.read(new ByteInputStream(sourceByteArray, sourceByteArray.length));

            ChannelResponseModel translate = null;

            Element rootElement = document.getRootElement();
            List<Element> dataList = rootElement.element("action").element("array").elements();
            for (Element data : dataList) {
                AsyncTransferItemVO vo = JSONObject.parseObject(data.getText(), AsyncTransferItemVO.class);
                //记录原目标语言，这里变为tt源语言
                String fromText = vo.getToText();
                TranslateRequestModel request = baseComponentV2.getTranslatorRequest("0:0:0:0", sourcesTask.getDeviceTag(),
                        System.currentTimeMillis() + sourcesTask.getDeviceTag(),
                        sourceFile.getLangId(),
                        targetFile.getLangId(),
                        null)
                        .toBuilder()
                        .translationMode(TranslationModeEnum.TT)
                        .data(fromText)
                        .build();
                translate = baseComponentV2.translate(request);
//                    if (!Boolean.TRUE.equals(translate.getSuccess())) {
//                        throw new ValidFailedException("翻译失败");
//                    }
                vo.setToText(translate.getText() == null ? "" : translate.getText());
                vo.setFromText(fromText);
                vo.setFrom(targetFile.getLangId());
                data.setText(JSONObject.toJSONString(vo));
//                    bean.element("toText").setText(translate.getText() == null ? "":translate.getText());
//                    bean.element("fromText").setText(fromText);
//                    bean.element("from").setText(targetFile.getLangId() + "");

            }

            String targetOssUrl = ossClient.put(folder, targetFile.getOssKey(), new ByteArrayInputStream(document.asXML().getBytes(StandardCharsets.UTF_8)))
                    .url(OSSUrlGetRequestParams.builder()
                            .key(targetFile.getOssKey())
                            .folder(folder)
                            .shutDown(Boolean.TRUE)
                            .build()
                    );

            //成功则上传至OSS并修改状态为成功，赋值OSSURL
            //否则修改状态为失败
            BigDecimal fileSize = FileUtil.getEndCompany(FileUtil.BYTE_TO_KB(BigDecimal.valueOf(document.asXML().getBytes().length)));
            if (translate == null) {
                throw new ValidFailedException("翻译失败");
            }
            targetTask.setChannelId(channelCache.getChannel(translate.getTranslatorName()));
            targetFile.setFileSize(fileSize);
            targetFile.setOssUrl(targetOssUrl);
            targetTask.setStatus(TranslateStatusEnum.SUCCESS.name());
            targetTask.setMsg(TranslateStatusEnum.SUCCESS.getDesc());
            //减少网盘余额
//            skyDriveConsume(SkydriveTypeEnum.LOCAL, fileSize, targetTask);

            CloudManagerMatchUserDTO userDTO = remoteCloudManagerDeviceApi.getByDevice(sourcesTask.getDeviceTag()).getData();

            String userId = null;
            if (userDTO != null) {
                userId = userDTO.getUserId();
            }

            //如果为云文件，同步至网盘
            if (StringUtil.isNotBlank(sourcesTask.getCloudFolderId())) {
                DeviceCloudFolderQueryDTO folderQueryDTO = new DeviceCloudFolderQueryDTO();
                folderQueryDTO.setFolderId(sourcesTask.getCloudFolderId());
                DeviceCloudFolder cloudFolder = remoteDeviceCloudFolderApi.getByFolderId(folderQueryDTO).getData();

                DeviceCloudFolder deviceCloudFolder = remoteDeviceCloudFileApi.syncTransFile(DeviceCloudFileInvokeDTO.builder()
                        .businessType(AppSystemCodeEnum.TRANS_RECORD.name())
                        .deviceTag(sourcesTask.getDeviceTag())
                        .name(targetFile.getFileName().replace("xml", "txt"))
                        .nickName(targetFile.getFileName().replace("xml", "txt"))
                        .fromId(targetTask.getSourceLangId())
                        .toId(targetFile.getLangId())
                        .size(fileSize)
                        .textUrl(targetOssUrl)
                        .asyncType(TransAsyncFileTypeEnum.SUB_FILE.name())
                        .classify(DeviceCloudFileTypeEnum.OTHER.name())
                        .folderId(cloudFolder.getParentId())
                        .userId(userId)
                        .resource(cloudFolder.getResource())
                        .taskNo(sourcesTask.getTaskNo())
                        .build()).getData();

                targetTask.setCloudFolderId(deviceCloudFolder.getId());
            }

            transCloudFileService.updateById(targetFile);
        } catch (Exception e) {
            targetTask.setStatus(TranslateStatusEnum.FAIL.name());
            targetTask.setMsg(TranslateStatusEnum.FAIL.getDesc());
            log.error("翻译文本出错", e);
        }
        updateById(targetTask);
    }

    @Override
    public void skyDriveConsume(SkydriveTypeEnum type, BigDecimal fileSize, TransAsyncSubTask task) {
//        TransCloudFile cloudFile = transCloudFileService.getById(task.getFileId());
//        String[] split = cloudFile.getOssKey().split("\\.");
//        //网盘消费
//        remoteSkydriveApi.consume(ReduceSkydriveBalanceDTO.builder()
//                .fileName(split[0])
//                .fileType(split[1])
//                .deviceTag(task.getDeviceTag())
//                .fileSize(fileSize)
//                .regionId(task.getRegionId())
//                .language(transLangService.getById(cloudFile.getLangId()).getLangNameZh())
//                .skydriveType(type.getCode())
//                .type(FileTypeEnum.TXT.getCode())
//                .type(type.getCode())
//                .build()
//        );
    }

    @Override
    public void skyDriveConsume(SkydriveTypeEnum type, BigDecimal fileSize, TransAsyncSubTask task, TransCloudFile transCloudFile) {
//        log.info("网盘扣除,文件请求{}", transCloudFile);
//        String[] split = transCloudFile.getFileName().split("\\.");
//        //网盘消费
//        remoteSkydriveApi.consume(ReduceSkydriveBalanceDTO.builder()
//                .fileName(split[0])
//                .fileType(split[1])
//                .deviceTag(task.getDeviceTag())
//                .fileSize(fileSize)
//                .regionId(task.getRegionId())
//                .language(transLangService.getById(transCloudFile.getLangId()).getLangNameZh())
//                .skydriveType(type.getCode())
//                .type(type.getCode())
//                .build()
//        );
    }

    @Override
    public IPage<AsyncTaskSkyDriveUseRecordSubTaskPageVO> subTaskUseRecord(AsyncTaskUseRecordSubTaskPageDTO dto) {
        return page(new Page<>(dto.getPageNum(), dto.getPageSize()),
                Wrappers.<TransAsyncSubTask>lambdaQuery()
                        .eq(TransAsyncSubTask::getTaskNo, dto.getTaskNo())
                        .eq(TransAsyncSubTask::getStatus, TranslateStatusEnum.SUCCESS.name())
                        .orderByDesc(TransAsyncSubTask::getCreateTime))
                .convert(subTask -> {
                    TransCloudFile cloudFile = transCloudFileService.getById(subTask.getFileId());
                    return AsyncTaskSkyDriveUseRecordSubTaskPageVO.convertAsyncTaskSkyDriveUseRecordPageVO(
                            cloudFile.getFileName(),
                            cloudFile.getFileSize(),
                            subTask.getStatus(),
                            cloudFile.getLangId(),
                            TranslateStatusEnum.getStatus(subTask.getStatus()).getDesc(),
                            subTask.getCreateTime(),
                            cloudFile.getOssUrl()
                    );
                });
    }
}