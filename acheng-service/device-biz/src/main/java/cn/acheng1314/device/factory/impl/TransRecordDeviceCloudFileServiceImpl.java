package cn.acheng1314.device.factory.impl;

import acheng1314.cn.exceptions.NotFoundException;
import acheng1314.cn.util.okhttp.HttpMethod;
import acheng1314.cn.util.okhttp.OkUtil;
import acheng1314.cn.util.okhttp.utils.ByteInputStream;
import acheng1314.cn.util.okhttp.utils.FileUtil;
import cn.acheng1314.device.dto.AppShareDTO;
import cn.acheng1314.device.entity.DeviceCloudFile;
import cn.acheng1314.device.entity.DeviceCloudFolder;
import cn.acheng1314.device.factory.DeviceCloudFileFactoryService;
import cn.acheng1314.device.service.IDeviceCloudFileService;
import cn.acheng1314.device.service.IDeviceCloudFolderService;
import cn.acheng1314.device.vo.DeviceCloudFile2VO;
import cn.acheng1314.device.vo.DeviceCloudFileVO;
import cn.acheng1314.device.vo.ShareTextVO;
import cn.acheng1314.trans.entity.TransLang;
import cn.acheng1314.trans.enums.TransAsyncFileTypeEnum;
import cn.acheng1314.trans.feign.RemoteTransLangApi;
import cn.acheng1314.trans.vo.AsyncTransferItemVO;
import cn.hutool.core.date.DateUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.github.houbb.heaven.util.lang.StringUtil;
import lombok.SneakyThrows;
import org.apache.commons.lang.StringUtils;
import org.dom4j.Document;
import org.dom4j.DocumentException;
import org.dom4j.Element;
import org.dom4j.io.SAXReader;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class TransRecordDeviceCloudFileServiceImpl implements DeviceCloudFileFactoryService {

    @Autowired
    private IDeviceCloudFileService deviceCloudFileService;

    @Autowired
    private IDeviceCloudFolderService deviceCloudFolderService;

    @Autowired
    private RemoteTransLangApi remoteTransLangApi;

    @Autowired
    private CloudFileShareComponent cloudFileShareComponent;

    @Override
    public DeviceCloudFile2VO getFileIds(AppShareDTO dto) {
        DeviceCloudFolder one = deviceCloudFolderService.getOne(Wrappers.<DeviceCloudFolder>lambdaQuery().eq(DeviceCloudFolder::getFileId, dto.getFileId()));
        if (null == one) {
            throw new NotFoundException("文件夹不存在！");
        }
        List<DeviceCloudFolder> folder = deviceCloudFolderService.list(Wrappers.<DeviceCloudFolder>lambdaQuery().eq(DeviceCloudFolder::getParentId, one.getParentId()));
        if (CollectionUtils.isEmpty(folder)) {
            throw new NotFoundException("文件夹不存在！");
        }
        List<String> fileIds = folder.stream().map(DeviceCloudFolder::getFileId).collect(Collectors.toList());
        List<DeviceCloudFile> files = deviceCloudFileService.list(Wrappers.<DeviceCloudFile>lambdaQuery().in(DeviceCloudFile::getFileId, fileIds));
        if (CollectionUtils.isEmpty(files)) {
            throw new NotFoundException("文件不存在！");
        }

        List<TransLang> data = remoteTransLangApi.getAll().getData();

        Map<String, String> idToImg = data.stream().filter(item -> org.apache.commons.lang.StringUtils.isNotBlank(item.getImg())).collect(Collectors.toMap(a -> a.getId().toString(), TransLang::getImg));
        Map<String, String> idToName = data.stream().filter(item -> StringUtils.isNotBlank(item.getLangNameZh())).collect(Collectors.toMap(a -> a.getId().toString(), TransLang::getLangNameZh));
        Map<String, String> idToCode = data.stream().filter(item -> StringUtils.isNotBlank(item.getLangNameEn())).collect(Collectors.toMap(a -> a.getId().toString(), TransLang::getLangNameEn));

        List<DeviceCloudFileVO> collect = files.stream().map(item -> getFileVO(item, idToImg, idToName, idToCode)).collect(Collectors.toList());
        DeviceCloudFile2VO vo = new DeviceCloudFile2VO();
        vo.setDeviceCloudFileVOS(collect);
        vo.setTitle(one.getName());
        return vo;
    }

    @Override
    public String download(AppShareDTO dto) throws DocumentException {
        DeviceCloudFile file = deviceCloudFileService.getOne(Wrappers.<DeviceCloudFile>lambdaQuery().eq(DeviceCloudFile::getFileId, dto.getFileId()));
        if (null == file) {
            throw new NotFoundException("文件不存在！");
        }
        String result = null;
        if (StringUtil.isNotBlank(file.getVoiceUrl()) && !file.getAsyncType().equals(TransAsyncFileTypeEnum.VOICE.name())) {
            result = convertTXT(OkUtil.instance(file.getVoiceUrl()).method(HttpMethod.GET).executeBytes());
        } else {
            if (StringUtil.isNotBlank(file.getTextUrl())) {
                result = convertTXT(OkUtil.instance(file.getTextUrl()).method(HttpMethod.GET).executeBytes());
            }
        }
        //获取源语言文本
        return result;
    }

    @SneakyThrows
    private DeviceCloudFileVO getFileVO(DeviceCloudFile fileIds, Map<String, String> idToImg, Map<String, String> idToName, Map<String, String> idToCode) {
        DeviceCloudFileVO deviceCloudFileVO = new DeviceCloudFileVO();
        LinkedList<ShareTextVO> shareTextVOS = null;
        if (StringUtil.isNotBlank(fileIds.getVoiceUrl()) && !fileIds.getAsyncType().equals(TransAsyncFileTypeEnum.VOICE.name())) {
            shareTextVOS = convertList(OkUtil.instance(fileIds.getVoiceUrl()).method(HttpMethod.GET).executeBytes());
        } else {
            if (StringUtil.isNotBlank(fileIds.getTextUrl())) {
                shareTextVOS = convertList(OkUtil.instance(fileIds.getTextUrl()).method(HttpMethod.GET).executeBytes());
            }
        }
        deviceCloudFileVO.setText(shareTextVOS);
        deviceCloudFileVO.setVoiceUrl(cloudFileShareComponent.convert2WavAndUpload(fileIds.getDeviceTag(), fileIds.getVoiceUrl()));
        deviceCloudFileVO.setAsyncType(fileIds.getAsyncType());
        deviceCloudFileVO.setNickName(fileIds.getNickName());
        deviceCloudFileVO.setSourceId(fileIds.getFromId());
        deviceCloudFileVO.setSourceName(idToName.get(fileIds.getFromId() == null ? null : fileIds.getFromId().toString()));
        deviceCloudFileVO.setSourceImg(idToImg.get(fileIds.getFromId() == null ? null : fileIds.getFromId().toString()));
        deviceCloudFileVO.setSourceCode(idToCode.get(fileIds.getFromId() == null ? null : fileIds.getFromId().toString()));
        deviceCloudFileVO.setTargetId(fileIds.getToId());
        deviceCloudFileVO.setTargetName(idToName.get(fileIds.getToId() == null ? null : fileIds.getToId().toString()));
        deviceCloudFileVO.setTargetImg(idToImg.get(fileIds.getToId() == null ? null : fileIds.getToId().toString()));
        deviceCloudFileVO.setTargetCode(idToCode.get(fileIds.getToId() == null ? null : fileIds.getToId().toString()));
        deviceCloudFileVO.setSize(FileUtil.addCompanyToString(fileIds.getSize()));
        deviceCloudFileVO.setTime(fileIds.getTime());
        deviceCloudFileVO.setFileId(fileIds.getFileId());
        deviceCloudFileVO.setBusinessType(fileIds.getBusinessType());
        return deviceCloudFileVO;
    }

    private String convertTXT(byte[] bytes) throws DocumentException {
        SAXReader reader = new SAXReader();
        Document document = reader.read(new ByteInputStream(bytes, bytes.length));
        Element rootElement = document.getRootElement();
        List<Element> dataList = rootElement.element("action").element("array").elements();
        String result = "";
        for (Element data : dataList) {
            AsyncTransferItemVO vo = JSONObject.parseObject(data.getText(), AsyncTransferItemVO.class);
            Long time = vo.getInterval();
            String date = DateUtil.date(time).toString();
            String fromText = vo.getToText();
            String toText = vo.getFromText();
            if (null != date) {
                result = result.concat(date).concat("\n");
            }
            if (StringUtil.isNotBlank(fromText) && !fromText.equals("null")) {
                result = result.concat(fromText).concat("\n");
            }
            if (StringUtil.isNotBlank(toText) && !toText.equals("null")) {
                result = result.concat(toText).concat("\n");
            }
            result = result.concat("\n");
        }
        return result;
    }

    private LinkedList<ShareTextVO> convertList(byte[] bytes) throws DocumentException {
        LinkedList<ShareTextVO> result = new LinkedList<>();
        SAXReader reader = new SAXReader();
        Document document = reader.read(new ByteInputStream(bytes, bytes.length));
        Element rootElement = document.getRootElement();
        List<Element> dataList = rootElement.element("action").element("array").elements();
        ShareTextVO shareTextVO;
        for (Element data : dataList) {
            AsyncTransferItemVO vo = JSONObject.parseObject(data.getText(), AsyncTransferItemVO.class);
            shareTextVO = new ShareTextVO();
            Long time = vo.getInterval();
            String date = DateUtil.date(time).toString();
            String fromText = vo.getToText();
            String toText = vo.getFromText();

            if (null != date) {
                shareTextVO.setTime(date);
            }

            if (StringUtil.isNotBlank(fromText) && !fromText.equals("null")) {
                shareTextVO.setFromText(fromText);
            }

            if (StringUtil.isNotBlank(toText) && !toText.equals("null")) {
                shareTextVO.setToText(toText);
            }
            shareTextVO.setEnd(Boolean.TRUE);
            result.add(shareTextVO);
        }
        return result;
    }

}
