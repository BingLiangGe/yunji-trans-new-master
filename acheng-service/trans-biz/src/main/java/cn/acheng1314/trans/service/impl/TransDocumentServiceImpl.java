package cn.acheng1314.trans.service.impl;

import acheng1314.cn.exceptions.ValidFailedException;
import acheng1314.cn.model.ResponseWrap;
import acheng1314.cn.util.SnowFlake;
import acheng1314.cn.util.okhttp.HttpMethod;
import acheng1314.cn.util.okhttp.OkUtil;
import cn.acheng1314.aliyun.OSSClient;
import cn.acheng1314.aliyun.enums.OSSBucketEnum;
import cn.acheng1314.aliyun.enums.OSSYunJiSpeechFolderEnum;
import cn.acheng1314.aliyun.model.OSSUrlGetRequestParams;
import cn.acheng1314.device.constant.SkydriveTypeEnum;
import cn.acheng1314.device.dto.DoDeviceTypeDTO;
import cn.acheng1314.device.dto.GetDeviceByTagDTO;
import cn.acheng1314.device.entity.Device;
import cn.acheng1314.device.entity.DeviceType;
import cn.acheng1314.device.feign.RemoteDeviceApi;
import cn.acheng1314.device.feign.RemoteDeviceTypeApi;
import cn.acheng1314.dog.DogServer;
import cn.acheng1314.dog.config.DogConfig;
import cn.acheng1314.dog.enums.DogFileTypeEnum;
import cn.acheng1314.dog.model.DogRequest;
import cn.acheng1314.dog.model.DogTransProgress;
import cn.acheng1314.dog.model.DogUploadResponse;
import cn.acheng1314.region.dto.GetRegionDTO;
import cn.acheng1314.region.feign.RemoteProviderApi;
import cn.acheng1314.region.vo.ServiceProviderVO;
import cn.acheng1314.trans.config.MeetingConfig;
import cn.acheng1314.trans.dto.TTFileResDTO;
import cn.acheng1314.trans.dto.TransDocDetailDTO;
import cn.acheng1314.trans.dto.TransDocReqDTO;
import cn.acheng1314.trans.dto.TransDocTransDTO;
import cn.acheng1314.trans.entity.TransAsyncDocSubTask;
import cn.acheng1314.trans.entity.TransCloudFile;
import cn.acheng1314.trans.entity.TransDocument;
import cn.acheng1314.trans.entity.TransLangDog;
import cn.acheng1314.trans.enums.CloudFileBusinessTypeEnum;
import cn.acheng1314.trans.enums.DocumentTransStatusEnum;
import cn.acheng1314.trans.mapper.TransDocumentMapper;
import cn.acheng1314.trans.service.ITransAsyncDocSubTaskService;
import cn.acheng1314.trans.service.ITransCloudFileService;
import cn.acheng1314.trans.service.ITransDocumentService;
import cn.acheng1314.trans.service.ITransLangDogService;
import cn.acheng1314.trans.vo.TransDocDetailVO;
import cn.hutool.core.bean.BeanUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import okhttp3.Response;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import javax.validation.ValidationException;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

@Slf4j
@Service("transDocumentService")
public class TransDocumentServiceImpl extends ServiceImpl<TransDocumentMapper, TransDocument> implements ITransDocumentService {

    @Autowired
    private RemoteDeviceApi remoteDeviceApi;

    @Autowired
    private RemoteProviderApi remoteProviderApi;

    @Autowired
    private DogConfig dogConfig;

    @Autowired
    private ITransLangDogService transLangDogService;

    @Autowired
    private ITransCloudFileService transCloudFileService;

    @Autowired
    private RemoteDeviceTypeApi remoteDeviceTypeApi;

    @Autowired
    private MeetingConfig meetingConfig;

    @Autowired
    private ITransAsyncDocSubTaskService transAsyncDocSubTaskService;

    /**
     * 文档翻译
     *
     * @return
     */
    public TTFileResDTO transDoc(TransDocReqDTO dto) {
        TTFileResDTO resDTO = new TTFileResDTO();
        ResponseWrap<Device> deviceResponse = remoteDeviceApi.getDeviceByTag(GetDeviceByTagDTO.builder().deviceTag(dto.getDeviceTag()).build());
        if (!Objects.equals(deviceResponse.getCode(), HttpStatus.OK.value())) {
            throw new ValidFailedException(deviceResponse.getMsg());
        }
        Device device = deviceResponse.getData();
        OSSClient ossClient = getOSSClient(dto.getDeviceTag());
        Boolean exist = ossClient.exist(OSSYunJiSpeechFolderEnum.getFolder(dto.getFolder()), dto.getFileKey());
        if (!exist) {
            throw new ValidFailedException("请检查文件是否存在");
        }

        List<TransLangDog> transLangDogs = transLangDogService.list();
        if (CollectionUtils.isEmpty(transLangDogs)) {
            throw new ValidFailedException("语言配置不正确");
        }

        String fromLang = "";
        String toLang = "";
        for (TransLangDog transLangDog : transLangDogs) {
            if (Objects.equals(transLangDog.getLangId(), dto.getFromId())) {
                fromLang = transLangDog.getLangNameEn();
            }
            if (Objects.equals(transLangDog.getLangId(), dto.getToId())) {
                toLang = transLangDog.getLangNameEn();
            }
        }

        byte[] file = ossClient.getByteArray(OSSYunJiSpeechFolderEnum.getFolder(dto.getFolder()), dto.getFileKey());
        UUID uuid = UUID.randomUUID();
        DogUploadResponse upload = DogServer.upload(DogRequest.builder()
                .file(file)
                .fileName(dto.getFileName())
                .from(fromLang)
                .nonceStr(uuid.toString())
                .to(toLang)
                .appKey(dogConfig.getAppKey())
                .privateKey(dogConfig.getPrivateKey())
                .build());

        if (!upload.getStatus()) {
            throw new ValidFailedException(upload.getMsg());
        }

        try {
            saveRecord(dto, upload, device);
        } catch (Exception e) {
            log.error("文档翻译异常, 设备号为:{}", device.getTag(), e);
            throw new ValidFailedException("文档翻译失败");
        }
        resDTO.setOrderNo(upload.getTid());
        return resDTO;
    }

    /**
     * 文档翻译
     *
     * @return
     */
    public TTFileResDTO transDoc(TransDocTransDTO dto) {
        TTFileResDTO resDTO = new TTFileResDTO();
        ResponseWrap<Device> deviceResponse = remoteDeviceApi.getDeviceByTag(GetDeviceByTagDTO.builder().deviceTag(dto.getDeviceTag()).build());
        if (!Objects.equals(deviceResponse.getCode(), HttpStatus.OK.value())) {
            throw new ValidFailedException(deviceResponse.getMsg());
        }
        Device device = deviceResponse.getData();

        byte[] file = OkUtil.instance(dto.getFileUrl()).executeBytes();
        if (file == null) {
            throw new ValidFailedException("请检查文件是否存在");
        }

        List<TransLangDog> transLangDogs = transLangDogService.list();
        if (CollectionUtils.isEmpty(transLangDogs)) {
            throw new ValidFailedException("语言配置不正确");
        }

        String fromLang = "";
        String toLang = "";
        for (TransLangDog transLangDog : transLangDogs) {
            if (Objects.equals(transLangDog.getLangId(), dto.getFromId())) {
                fromLang = transLangDog.getLangNameEn();
            }
            if (Objects.equals(transLangDog.getLangId(), dto.getToId())) {
                toLang = transLangDog.getLangNameEn();
            }
        }

        DogUploadResponse upload = DogServer.upload(DogRequest.builder()
                .file(file)
                .nonceStr(SnowFlake.nextId() + "")
                .appKey(dogConfig.getAppKey())
                .privateKey(dogConfig.getPrivateKey())
                .fileName(dto.getFileName())
//                .dtype(dto.getToFileType())
                .from(fromLang)
                .to(toLang)
                .build());

        if (!upload.getStatus()) {
            throw new ValidFailedException(upload.getMsg());
        }

        try {
            TransDocReqDTO transDocReqDTO = new TransDocReqDTO();
            BeanUtils.copyProperties(dto, transDocReqDTO);
            saveRecord(transDocReqDTO, upload, device);
        } catch (Exception e) {
            log.error("文档翻译异常, 设备号为:{}", device.getTag(), e);
            throw new ValidFailedException("文档翻译失败");
        }
        resDTO.setOrderNo(upload.getTid());
        return resDTO;
    }

    @Override
    public TransDocDetailVO detail(TransDocDetailDTO dto) {
        TransDocDetailVO transDocDetailVO = new TransDocDetailVO();
        TransDocument transDocument = getOne(Wrappers.<TransDocument>lambdaQuery().eq(TransDocument::getOrderNo, dto.getOrderNo()));
        if (null == transDocument) {
            throw new ValidFailedException("订单号码不存在");
        }
        TransCloudFile cloudFile = transCloudFileService.getById(transDocument.getTargetFileId());
        if (cloudFile != null) {
            transDocDetailVO.setFileName(cloudFile.getFileName());
            transDocDetailVO.setFileSize(cloudFile.getFileSize());
            transDocDetailVO.setFileUrl(cloudFile.getOssUrl());
        }
        transDocDetailVO.setStatus(transDocument.getStatus());
        return transDocDetailVO;
    }

    @Transactional
    void saveRecord(TransDocReqDTO dto, DogUploadResponse upload, Device device) {

        DeviceType type = remoteDeviceTypeApi.getDeviceTypeByTag(DoDeviceTypeDTO.builder().deviceTag(dto.getDeviceTag()).build()).getData();

        TransCloudFile transCloudFile = new TransCloudFile();
        String fileId = SnowFlake.nextId() + "";
        transCloudFile.setFileId(fileId);
        transCloudFile.setBusinessType(CloudFileBusinessTypeEnum.DOC.name());
        transCloudFile.setRegionId(device.getRegionId());
        transCloudFile.setFileName(dto.getFileName());
        transCloudFile.setFileSize(dto.getFileSize());
        transCloudFile.setLangId(dto.getFromId());
        transCloudFile.setOssUrl(dto.getFileUrl());
        transCloudFile.setOssFolder(dto.getFolder());
        transCloudFile.setOssKey(dto.getFileKey());
        transCloudFile.setSkyDriveType(SkydriveTypeEnum.LOCAL.getCode());
        transCloudFile.setFileType(dto.getFileType());
        transCloudFile.setDeviceTag(dto.getDeviceTag());
        transCloudFile.setDeviceType(type.getName());
        transCloudFileService.save(transCloudFile);

        TransDocument transDocument = new TransDocument();
        transDocument.setSourceLangId(dto.getFromId());
        transDocument.setTargetLangId(dto.getToId());
        transDocument.setSourceFileId(fileId);
        transDocument.setDeviceTag(dto.getDeviceTag());
        transDocument.setFileName(dto.getFileName());
        transDocument.setFileType(dto.getFileType());
        transDocument.setOrderNo(upload.getTid());
        transDocument.setRegionId(device.getRegionId());
        transDocument.setStatus(DocumentTransStatusEnum.DOING.name());
        transDocument.setExt(dto.getExt());
        this.save(transDocument);
    }

    /**
     * 每5分钟执行一次，查询翻译进度
     */
    @Scheduled(cron = "0 */1 * * * ?")
    public void process() {
        List<TransDocument> transDocuments = this.list(Wrappers.<TransDocument>lambdaQuery()
                .eq(TransDocument::getIsDel, 0)
                .eq(TransDocument::getStatus, DocumentTransStatusEnum.DOING.name()));
        if (CollectionUtils.isEmpty(transDocuments)) {
            return;
        }
        for (TransDocument transDocument : transDocuments) {
            try {
                OSSClient ossClient = getOSSClient(transDocument.getDeviceTag());
                DogTransProgress dogTransProgress = DogServer.transProgress(DogRequest.builder()
                        .tid(transDocument.getOrderNo())
                        .privateKey(dogConfig.getPrivateKey())
                        .appKey(dogConfig.getAppKey())
                        .nonceStr(SnowFlake.nextId() + "")
                        .build());
                //314:翻译完成 313:正在翻译
                if (dogTransProgress.getDataStatus().equals("314")) {
                    DogFileTypeEnum typeValue = DogFileTypeEnum.getTypeValue(dogTransProgress.getDocType());
                    if (null == typeValue) {
                        throw new ValidationException("翻译狗文件类型不存在:" + dogTransProgress.getDocType());
                    }
                    Response file = DogServer.download(DogRequest.builder()
                            .appKey(dogConfig.getAppKey())
                            //2：翻译后的pdf文件
                            //3：翻译后的word文件
                            .dtype(typeValue.getValue())
                            .privateKey(dogConfig.getPrivateKey())
                            .nonceStr(SnowFlake.nextId() + "")
                            .tid(transDocument.getOrderNo())
                            .build());
                    if (file.header("Content-Type").equals("application/octet-stream;charset=UTF-8")) {
                        TransCloudFile transCloudFile = downloadFile(transDocument, file.body().bytes(), ossClient, dogTransProgress);

                        TransDocTransDTO transDocTransDTO = new TransDocTransDTO();
                        transDocTransDTO.setDeviceTag(transDocument.getDeviceTag());
                        transDocTransDTO.setExt(transDocument.getExt());
                        transDocTransDTO.setFileName(transDocument.getFileName());
                        transDocTransDTO.setFileSize(transCloudFile.getFileSize());
                        transDocTransDTO.setFileType(transDocument.getFileType());
                        transDocTransDTO.setFileUrl(transCloudFile.getOssUrl());
                        transDocTransDTO.setFromId(transDocument.getSourceLangId());
                        transDocTransDTO.setToId(transDocument.getTargetLangId());
                        transDocTransDTO.setStatus(DocumentTransStatusEnum.SUCCESS.name());
                        transDocTransDTO.setDocNum(123);
                        OkUtil.instance(meetingConfig.getCallbackurl()).method(HttpMethod.POST)
                                .jsonPost()
                                .params(BeanUtil.beanToMap(transDocTransDTO))
                                .execute();
                    } else {
                        String str = new String(file.body().bytes());
                        JSONObject object = JSONObject.parseObject(str);
                        this.update(Wrappers.<TransDocument>lambdaUpdate()
                                .eq(TransDocument::getId, transDocument.getId())
                                .set(TransDocument::getStatus, DocumentTransStatusEnum.FAIL)
                                .set(TransDocument::getMessage, object.getString("message")));

                        TransDocTransDTO transDocTransDTO = new TransDocTransDTO();
                        transDocTransDTO.setExt(transDocument.getExt());
                        transDocTransDTO.setStatus(DocumentTransStatusEnum.FAIL.name());
                        OkUtil.instance(meetingConfig.getCallbackurl()).method(HttpMethod.POST)
                                .jsonPost()
                                .params(BeanUtil.beanToMap(transDocTransDTO))
                                .execute();
                    }
                } else if (!dogTransProgress.getDataStatus().equals("313")) {
                    this.update(Wrappers.<TransDocument>lambdaUpdate()
                            .eq(TransDocument::getId, transDocument.getId())
                            .set(TransDocument::getStatus, DocumentTransStatusEnum.FAIL)
                            .set(TransDocument::getMessage, dogTransProgress.getMsg()));
                    TransDocTransDTO transDocTransDTO = new TransDocTransDTO();
                    transDocTransDTO.setExt(transDocument.getExt());
                    transDocTransDTO.setStatus(DocumentTransStatusEnum.FAIL.name());
                    OkUtil.instance(meetingConfig.getCallbackurl()).method(HttpMethod.POST)
                            .jsonPost()
                            .params(BeanUtil.beanToMap(transDocTransDTO))
                            .execute();
                }
                ossClient.shutDown();
            } catch (IOException e) {
                log.error("文档翻译异常, orderNo:{}, orderId:{}", transDocument.getOrderNo(), transDocument.getId(), e);
            }

        }
    }

    @Transactional
    TransCloudFile downloadFile(TransDocument transDocument, byte[] file, OSSClient ossClient, DogTransProgress dogTransProgress) {
        String targetFileKey = SnowFlake.nextId() + "";

        DeviceType type = remoteDeviceTypeApi.getDeviceTypeByTag(DoDeviceTypeDTO.builder().deviceTag(transDocument.getDeviceTag()).build()).getData();

        String url = ossClient.put(OSSYunJiSpeechFolderEnum.TT_FILE, targetFileKey + "." + dogTransProgress.getDocType(), new ByteArrayInputStream(file))
                .url(OSSUrlGetRequestParams.builder()
                        .key(targetFileKey + "." + dogTransProgress.getDocType())
                        .folder(OSSYunJiSpeechFolderEnum.TT_FILE)
                        .build());

        TransCloudFile transCloudFile = new TransCloudFile();
        transCloudFile.setFileType(dogTransProgress.getDocType());
        transCloudFile.setDeviceTag(transDocument.getDeviceTag());
        transCloudFile.setFileId(targetFileKey);
        transCloudFile.setRegionId(transDocument.getRegionId());
        transCloudFile.setDeviceType(type.getName());
        transCloudFile.setFileName(transDocument.getFileName());
        transCloudFile.setFileSize(new BigDecimal(file.length).divide(new BigDecimal(1024), 0, RoundingMode.HALF_DOWN));
        transCloudFile.setLangId(transDocument.getTargetLangId());
        transCloudFile.setOssUrl(url);
        transCloudFile.setOssFolder(OSSYunJiSpeechFolderEnum.TT_FILE.getName());
        transCloudFile.setOssKey(targetFileKey);
        transCloudFile.setSkyDriveType(SkydriveTypeEnum.LOCAL.name());
        transCloudFile.setBusinessType(CloudFileBusinessTypeEnum.DOC.name());
        transCloudFileService.save(transCloudFile);

        this.update(Wrappers.<TransDocument>lambdaUpdate()
                .eq(TransDocument::getId, transDocument.getId())
                .set(TransDocument::getTargetFileId, transCloudFile.getFileId())
                .set(TransDocument::getStatus, DocumentTransStatusEnum.SUCCESS));

        TransAsyncDocSubTask one = transAsyncDocSubTaskService.getOne(Wrappers.<TransAsyncDocSubTask>lambdaQuery()
                .eq(TransAsyncDocSubTask::getOrderNo, transDocument.getOrderNo()));
        if (null != one) {
            one.setFileId(transCloudFile.getFileId());
            one.setFileSize(transCloudFile.getFileSize());
            one.setLangId(transCloudFile.getLangId());
            transAsyncDocSubTaskService.updateById(one);
        }

        return transCloudFile;
    }

    private OSSClient getOSSClient(String deviceTag) {
        ResponseWrap<Device> deviceResponse = remoteDeviceApi.getDeviceByTag(GetDeviceByTagDTO.builder().deviceTag(deviceTag).build());
        if (!Objects.equals(deviceResponse.getCode(), HttpStatus.OK.value())) {
            throw new ValidFailedException(deviceResponse.getMsg());
        }
        Device device = deviceResponse.getData();
        if (null == device) {
            throw new ValidFailedException("设备不存在");
        }
        ServiceProviderVO providerVO = remoteProviderApi.getProviderByRegionId(GetRegionDTO.builder().regionId(device.getRegionId()).build()).getData();
        return OSSClient.Builder(OSSBucketEnum.YJ_SPEECH_HK, providerVO.getOss());
    }

}
