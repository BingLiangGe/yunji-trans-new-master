package cn.acheng1314.device.factory.impl;

import acheng1314.cn.exceptions.NotFoundException;
import acheng1314.cn.util.okhttp.HttpMethod;
import acheng1314.cn.util.okhttp.OkUtil;
import acheng1314.cn.util.okhttp.utils.ByteInputStream;
import acheng1314.cn.util.okhttp.utils.FileUtil;
import cn.acheng1314.device.dto.AppShareDTO;
import cn.acheng1314.device.dto.share.ASRShareModel;
import cn.acheng1314.device.dto.share.ATSShareModel;
import cn.acheng1314.device.entity.DeviceCloudFile;
import cn.acheng1314.device.factory.DeviceCloudFileFactoryService;
import cn.acheng1314.device.service.IDeviceCloudFileService;
import cn.acheng1314.device.vo.DeviceCloudFile2VO;
import cn.acheng1314.device.vo.DeviceCloudFileVO;
import cn.acheng1314.device.vo.ShareTextVO;
import cn.acheng1314.trans.entity.TransLang;
import cn.acheng1314.trans.feign.RemoteTransLangApi;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import jodd.util.StringUtil;
import org.apache.commons.lang.StringUtils;
import org.dom4j.Document;
import org.dom4j.DocumentException;
import org.dom4j.Element;
import org.dom4j.io.SAXReader;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class AtsDeviceCloudFileServiceImpl implements DeviceCloudFileFactoryService {

    @Autowired
    private IDeviceCloudFileService deviceCloudFileService;

    @Autowired
    private RemoteTransLangApi remoteTransLangApi;

    @Autowired
    private CloudFileShareComponent cloudFileShareComponent;

    @Override
    public DeviceCloudFile2VO getFileIds(AppShareDTO dto) throws DocumentException {
        List<TransLang> data = remoteTransLangApi.getAll().getData();

        Map<String, String> idToImg = data.stream().filter(item -> org.apache.commons.lang.StringUtils.isNotBlank(item.getImg())).collect(Collectors.toMap(a -> a.getId().toString(), TransLang::getImg));
        Map<String, String> idToName = data.stream().filter(item -> StringUtils.isNotBlank(item.getLangNameZh())).collect(Collectors.toMap(a -> a.getId().toString(), TransLang::getLangNameZh));
        Map<String, String> idToCode = data.stream().filter(item -> StringUtils.isNotBlank(item.getLangNameEn())).collect(Collectors.toMap(a -> a.getId().toString(), TransLang::getLangNameEn));

        DeviceCloudFile one = deviceCloudFileService.getOne(Wrappers.<DeviceCloudFile>lambdaQuery().eq(DeviceCloudFile::getFileId, dto.getFileId()));
        if (null == one) {
            throw new NotFoundException("文件不存在！");
        }
        DeviceCloudFileVO deviceCloudFileVO = new DeviceCloudFileVO();
        deviceCloudFileVO.setNickName(one.getNickName());
        deviceCloudFileVO.setText(convertList(OkUtil.instance(one.getTextUrl()).method(HttpMethod.GET).executeBytes(), idToImg, idToName));
        deviceCloudFileVO.setVoiceUrl(cloudFileShareComponent.convert2WavAndUpload(one.getDeviceTag(), one.getVoiceUrl()));
        deviceCloudFileVO.setAsyncType(one.getAsyncType());
        deviceCloudFileVO.setSourceId(one.getFromId());
        deviceCloudFileVO.setSourceName(idToName.get(one.getFromId() == null ? null : one.getFromId().toString()));
        deviceCloudFileVO.setSourceImg(idToImg.get(one.getFromId() == null ? null : one.getFromId().toString()));
        deviceCloudFileVO.setSourceCode(idToCode.get(one.getFromId() == null ? null : one.getFromId().toString()));
        deviceCloudFileVO.setTargetId(one.getToId());
        deviceCloudFileVO.setTargetName(idToName.get(one.getToId() == null ? null : one.getToId().toString()));
        deviceCloudFileVO.setTargetImg(idToImg.get(one.getToId() == null ? null : one.getToId().toString()));
        deviceCloudFileVO.setTargetCode(idToCode.get(one.getToId() == null ? null : one.getToId().toString()));
        deviceCloudFileVO.setSize(FileUtil.addCompanyToString(one.getSize()));
        deviceCloudFileVO.setTime(one.getTime());
        deviceCloudFileVO.setFileId(one.getFileId());
        deviceCloudFileVO.setBusinessType(dto.getBusinessType());
        ArrayList<DeviceCloudFileVO> objects = new ArrayList<>();
        objects.add(deviceCloudFileVO);

        DeviceCloudFile2VO vo = new DeviceCloudFile2VO();
        vo.setDeviceCloudFileVOS(objects);
        vo.setTitle(one.getName());
        return vo;
    }

    @Override
    public String download(AppShareDTO dto) throws DocumentException {
        DeviceCloudFile one = deviceCloudFileService.getOne(Wrappers.<DeviceCloudFile>lambdaQuery().eq(DeviceCloudFile::getFileId, dto.getFileId()));
        if (null == one) {
            throw new NotFoundException("文件不存在！");
        }
        return convertTXT(OkUtil.instance(one.getTextUrl()).method(HttpMethod.GET).executeBytes());
    }

    private String convertTXT(byte[] bytes) throws DocumentException {
        SAXReader reader = new SAXReader();
        Document document = reader.read(new ByteInputStream(bytes, bytes.length));
        Element rootElement = document.getRootElement();
        List<Element> dataList = rootElement.element("action").element("array").elements();
        String result = "";
        for (Element data : dataList) {
            ATSShareModel atsShareModel = JSONObject.parseObject(data.getText(), ATSShareModel.class);
            String fromText = atsShareModel.getFromText();
            if (StringUtil.isNotEmpty(fromText)) {
                result = result.concat(fromText).concat("\n");
            }
            String toText = atsShareModel.getToText();
            if (StringUtil.isNotEmpty(toText)) {
                result = result.concat(toText).concat("\n");
            }
            result = result.concat("\n");
        }
        return result;
    }

    private List<ShareTextVO> convertList(byte[] bytes, Map<String, String> idToImg, Map<String, String> idToName) throws DocumentException {
        List<ShareTextVO> result = new LinkedList<>();
        ShareTextVO shareTextVO;
        SAXReader reader = new SAXReader();
        Document document = reader.read(new ByteInputStream(bytes, bytes.length));
        Element rootElement = document.getRootElement();
        List<Element> dataList = rootElement.element("action").element("array").elements();
        for (Element data : dataList) {
            ATSShareModel atsShareModel = JSONObject.parseObject(data.getText(), ATSShareModel.class);
            shareTextVO = new ShareTextVO();
            Boolean isLeft = atsShareModel.getIsLeft();
            if (isLeft != null) {
                shareTextVO.setIsLeft(isLeft.toString());
            }
            String fromText = atsShareModel.getFromText();
            if (StringUtil.isNotEmpty(fromText) && !fromText.equals("null")) {
                shareTextVO.setFromText(fromText);
            }
            String toText = atsShareModel.getToText();
            if (StringUtil.isNotEmpty(toText) && !toText.equals("null")) {
                shareTextVO.setToText(toText);
            }
            Integer fromId = atsShareModel.getFromId();
            if (null != fromId) {
                shareTextVO.setFromId(fromId.toString());
                shareTextVO.setFromImg(idToImg.get(fromId.toString()));
                shareTextVO.setFromName(idToName.get(fromId.toString()));
            }
            Integer toId = atsShareModel.getToId();
            if (toId != null) {
                shareTextVO.setToId(toId.toString());
                shareTextVO.setToImg(idToImg.get(toId.toString()));
                shareTextVO.setToName(idToName.get(toId.toString()));
            }
            shareTextVO.setEnd(Boolean.TRUE);
            result.add(shareTextVO);
        }
        return result;
    }


}
