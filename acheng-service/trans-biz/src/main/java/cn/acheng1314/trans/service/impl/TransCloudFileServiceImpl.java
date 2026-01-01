package cn.acheng1314.trans.service.impl;

import acheng1314.cn.enums.AudioFormatEnum;
import acheng1314.cn.exceptions.ValidFailedException;
import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import acheng1314.cn.util.Assert;
import acheng1314.cn.util.SnowFlake;
import cn.acheng1314.aliyun.OSSClient;
import cn.acheng1314.aliyun.enums.OSSBucketEnum;
import cn.acheng1314.aliyun.enums.OSSYunJiSpeechFolderEnum;
import cn.acheng1314.aliyun.model.OSSUrlGetRequestParams;
import cn.acheng1314.device.constant.SkydriveTypeEnum;
import cn.acheng1314.device.dto.GetDeviceByTagDTO;
import cn.acheng1314.device.dto.skydrive.ReFoundSkydriveBalanceDTO;
import cn.acheng1314.device.dto.skydrive.ReduceSkydriveBalanceDTO;
import cn.acheng1314.device.entity.Device;
import cn.acheng1314.device.entity.DeviceSkydriveBalance;
import cn.acheng1314.device.feign.RemoteDeviceApi;
import cn.acheng1314.device.feign.RemoteSkydriveApi;
import cn.acheng1314.region.dto.GetRegionDTO;
import cn.acheng1314.region.entity.Region;
import cn.acheng1314.region.feign.RemoteProviderApi;
import cn.acheng1314.region.feign.RemoteRegionApi;
import cn.acheng1314.region.vo.ServiceProviderVO;
import cn.acheng1314.trans.dto.TransCloudFileDTO;
import cn.acheng1314.trans.dto.TransCloudFilePageDTO;
import cn.acheng1314.trans.dto.TransCloudFileRemoveDTO;
import cn.acheng1314.trans.dto.TransCloudFileUploadDTO;
import cn.acheng1314.trans.entity.TransCloudFile;
import cn.acheng1314.trans.entity.TransLang;
import cn.acheng1314.trans.mapper.TransCloudFileMapper;
import cn.acheng1314.trans.service.ITransCloudFileService;
import cn.acheng1314.trans.service.ITransLangService;
import cn.acheng1314.trans.vo.TransCloudFileVO;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.net.URL;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service("transCloudFileService")
public class TransCloudFileServiceImpl extends ServiceImpl<TransCloudFileMapper, TransCloudFile> implements ITransCloudFileService {

    @Autowired
    private RemoteDeviceApi remoteDeviceApi;

    @Autowired
    private RemoteProviderApi remoteProviderApi;

    @Autowired
    private RemoteSkydriveApi remoteSkydriveApi;

    @Autowired
    private ITransLangService transLangService;


    @Transactional
    @Override
    public String saveFile(TransCloudFileDTO dto) {
        TransCloudFile transCloudFile = new TransCloudFile();
        BeanUtils.copyProperties(dto, transCloudFile);
        String fileId = SnowFlake.nextId() + "";
        transCloudFile.setFileId(fileId);
        Device device = getDevice(dto.getDeviceTag());

        OSSClient ossClient = getOssClient(device.getRegionId());
        if (!ossClient.exist(OSSYunJiSpeechFolderEnum.getFolder(dto.getFolder()), dto.getKey())) {
            throw new ValidFailedException("文件未上传");
        }
        URL url = ossClient.uploadUrl(OSSYunJiSpeechFolderEnum.getFolder(dto.getFolder()), dto.getKey(), Boolean.TRUE);

        TransCloudFile one = this.getOne(Wrappers.<TransCloudFile>lambdaQuery()
                .eq(TransCloudFile::getOssFolder, dto.getFolder())
                .eq(TransCloudFile::getOssKey, dto.getKey()));
        if (null != one) {
            throw new ValidFailedException("文件已经存在");
        }

//        //消费网盘容量
//        TransLang lang = transLangService.getById(dto.getLanguageId());
//        ReduceSkydriveBalanceDTO reduceSkydriveBalanceDTO = new ReduceSkydriveBalanceDTO();
//        reduceSkydriveBalanceDTO.setDeviceTag(dto.getDeviceTag());
//        reduceSkydriveBalanceDTO.setFileName(dto.getFileName());
//        reduceSkydriveBalanceDTO.setFileSize(dto.getFileSize());
//        reduceSkydriveBalanceDTO.setFileType(dto.getFileType());
//        reduceSkydriveBalanceDTO.setRegionId(device.getRegionId());
//        reduceSkydriveBalanceDTO.setSkydriveType(SkydriveTypeEnum.LOCAL.getCode());
//        reduceSkydriveBalanceDTO.setType(SkydriveTypeEnum.LOCAL.getCode());
//        reduceSkydriveBalanceDTO.setLanguage(lang.getLangNameZh());
//        ResponseWrap<DeviceSkydriveBalance> consume = remoteSkydriveApi.consume(reduceSkydriveBalanceDTO);
//        if (!Objects.equals(consume.getCode(), HttpStatus.OK.value())) {
//            throw new ValidFailedException(consume.getMsg());
//        }

        transCloudFile.setFileId(SnowFlake.nextId() + "");
        transCloudFile.setRegionId(device.getRegionId());
        transCloudFile.setOssUrl(url.toString());
        transCloudFile.setOssFolder(dto.getFolder());
        transCloudFile.setLangId(dto.getLanguageId());
        transCloudFile.setTime(dto.getTime());
        transCloudFile.setOssKey(dto.getKey());
        transCloudFile.setSkyDriveType(SkydriveTypeEnum.LOCAL.getCode());
        this.save(transCloudFile);
        return fileId;
    }

    @Override
    public void rename(String fileId, String fileName) {
        TransCloudFile transCloudFile = this.getById(fileId);
        if (null == transCloudFile) throw new ValidFailedException("记录不存在");
        this.update(Wrappers.<TransCloudFile>lambdaUpdate().eq(TransCloudFile::getFileId, fileId).set(StringUtils.isNotBlank(fileName), TransCloudFile::getFileName, fileName));
    }

    @Override
    public PageVo<TransCloudFileVO> getPage(TransCloudFilePageDTO dto) {
        IPage<TransCloudFile> page = this.page(new Page<>(dto.getPageNum(), dto.getPageSize()), Wrappers.<TransCloudFile>lambdaQuery()
                .eq(StringUtils.isNotBlank(dto.getDeviceTag()), TransCloudFile::getDeviceTag, dto.getDeviceTag())
                .eq(StringUtils.isNotBlank(dto.getDeviceType()), TransCloudFile::getDeviceType, dto.getDeviceTag())
                .eq(StringUtils.isNotBlank(dto.getFileName()), TransCloudFile::getFileName, dto.getFileName())
                .eq(StringUtils.isNotBlank(dto.getFileSize()), TransCloudFile::getFileSize, dto.getFileSize())
                .eq(StringUtils.isNotBlank(dto.getFileType()), TransCloudFile::getFileType, dto.getFileType())
                .eq(StringUtils.isNotBlank(dto.getSkyDriveType()), TransCloudFile::getSkyDriveType, dto.getSkyDriveType())
                .eq(StringUtils.isNotBlank(dto.getBusinessType()), TransCloudFile::getBusinessType, dto.getBusinessType()));
        if (null == page) {
            return null;
        }

        List<TransLang> list = transLangService.list();
        List<TransCloudFile> records = page.getRecords();
        List<TransCloudFileVO> result = new ArrayList<>();
        records.forEach(record -> {
            TransCloudFileVO transCloudFileVO = new TransCloudFileVO();
            transCloudFileVO.setLanguageId(record.getLangId());
            BeanUtils.copyProperties(record, transCloudFileVO);
            list.forEach(lang -> {
                if (Objects.equals(lang.getId().intValue(), (record.getLangId()))) {
                    transCloudFileVO.setLanguageName(lang.getLangNameZh());
                }
            });
            result.add(transCloudFileVO);
        });
        PageVo<TransCloudFileVO> pageVo = new PageVo<>();
        pageVo.setData(result);
        pageVo.setPageNum(page.getCurrent());
        pageVo.setPageSize(page.getSize());
        pageVo.setTotal(page.getTotal());
        return pageVo;
    }

    private Device getDevice(String deviceTag) throws ValidFailedException {
        ResponseWrap<Device> deviceByTag = remoteDeviceApi.getDeviceByTag(GetDeviceByTagDTO.builder().deviceTag(deviceTag).build());
        if (!Objects.equals(deviceByTag.getCode(), HttpStatus.OK.value())) {
            throw new ValidFailedException(deviceByTag.getMsg());
        }
        Device data = deviceByTag.getData();
        if (null == data) {
            throw new ValidFailedException("设备信息不存在");
        }
        return data;
    }

    private OSSClient getOssClient(Integer regionId) throws ValidFailedException {
        ResponseWrap<ServiceProviderVO> providerByRegionId = remoteProviderApi.getProviderByRegionId(GetRegionDTO.builder().regionId(regionId).build());
        if (!Objects.equals(providerByRegionId.getCode(), HttpStatus.OK.value())) {
            throw new ValidFailedException(providerByRegionId.getMsg());
        }

        ServiceProviderVO provider = providerByRegionId.getData();
        if (null == provider) {
            throw new ValidFailedException("服务商信息不存在");
        }

        return OSSClient.Builder(OSSBucketEnum.YJ_SPEECH_HK, provider.getOss());
    }

    @Override
    public String getFileFormat(String fileName) {
        //校验文件格式是否合法
        String[] split = fileName.split("\\.");
        Assert.check(split.length < 2, "文件名后需带有文件格式");
        Assert.check(split.length > 2, "文件名非法，除文件格式外，不允许出现 . 字符");
        Set<String> aAsrFormats = Arrays.stream(AudioFormatEnum.values()).map(Enum::toString).collect(Collectors.toSet());
        Assert.check(!aAsrFormats.contains(split[1]), "文件格式不支持，支持的文件格式为：" + aAsrFormats.toString());
        return split[1];
    }

    @Override
    public TransCloudFile uploadFile(TransCloudFileUploadDTO dto) {
        Device device = getDevice(dto.getDeviceTag());

        OSSClient ossClient = getOssClient(device.getRegionId());
        String url = ossClient.put(OSSYunJiSpeechFolderEnum.getFolder(dto.getOssFolder()), dto.getOssKey(), dto.getData())
                .url(OSSUrlGetRequestParams.builder().key(dto.getOssKey()).folder(OSSYunJiSpeechFolderEnum.getFolder(dto.getOssFolder())).shutDown(Boolean.TRUE).build());

        String id = SnowFlake.nextId() + "";
        TransCloudFile transCloudFile = new TransCloudFile();
        BeanUtils.copyProperties(dto, transCloudFile);
        transCloudFile.setFileId(id);
        transCloudFile.setOssUrl(url);
        transCloudFile.setRegionId(device.getRegionId());
        transCloudFile.setLangId(dto.getLangId());
        this.save(transCloudFile);
        return transCloudFile;
    }

    @Transactional
    @Override
    public void delete(TransCloudFileRemoveDTO dto) {

        TransCloudFile cloudFile = this.getById(dto.getFileId());

        if (null == cloudFile) {
            return;
        }

        Device device = remoteDeviceApi.getDeviceByTag(GetDeviceByTagDTO.builder().deviceTag(dto.getDeviceTag()).build()).getData();
        if (null == device) {
            throw new ValidFailedException("设备信息不存在");
        }
        ServiceProviderVO providerVO = remoteProviderApi.getProviderByRegionId(GetRegionDTO.builder().regionId(device.getRegionId()).build()).getData();
        if (null == providerVO) {
            throw new ValidFailedException("渠道配置信息不存在");
        }
        //删除云文件
        OSSClient builder = OSSClient.Builder(OSSBucketEnum.YJ_SPEECH_HK, providerVO.getOss());
        builder.delete(OSSYunJiSpeechFolderEnum.getFolder(cloudFile.getOssFolder()), cloudFile.getOssKey()).shutDown();


        //回退网盘余额
        ResponseWrap<Boolean> responseWrap = remoteSkydriveApi.reFound(ReFoundSkydriveBalanceDTO.builder()
                .deviceTag(cloudFile.getDeviceTag())
                .type(cloudFile.getSkyDriveType())
                .regionId(cloudFile.getRegionId())
                .fileSize(cloudFile.getFileSize())
                .build());
        if (!Objects.equals(responseWrap.getCode(), HttpStatus.OK.value())) {
            log.error("------>云文件删除失败，请求参数:{}, 失败原因：{}", JSONObject.toJSONString(dto), responseWrap.getMsg());
            throw new ValidFailedException("删除失败，网盘余额退回失败");
        }

        this.removeById(cloudFile.getFileId());

    }


}
