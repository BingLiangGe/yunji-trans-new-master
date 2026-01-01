package cn.acheng1314.device.factory.impl;

import acheng1314.cn.exceptions.NotFoundException;
import acheng1314.cn.util.okhttp.HttpMethod;
import acheng1314.cn.util.okhttp.OkUtil;
import acheng1314.cn.util.okhttp.utils.ByteInputStream;
import acheng1314.cn.util.okhttp.utils.FileUtil;
import cn.acheng1314.device.dto.AppShareDTO;
import cn.acheng1314.device.dto.share.ATSShareModel;
import cn.acheng1314.device.dto.share.STNShareModel;
import cn.acheng1314.device.entity.DeviceCloudFile;
import cn.acheng1314.device.factory.DeviceCloudFileFactoryService;
import cn.acheng1314.device.service.IDeviceCloudFileService;
import cn.acheng1314.device.vo.DeviceCloudFile2VO;
import cn.acheng1314.device.vo.DeviceCloudFileVO;
import cn.acheng1314.device.vo.ShareTextVO;
import cn.acheng1314.trans.entity.TransLang;
import cn.acheng1314.trans.feign.RemoteTransLangApi;
import cn.hutool.core.date.DateUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.github.houbb.heaven.util.lang.StringUtil;
import org.apache.commons.lang.StringUtils;
import org.dom4j.Document;
import org.dom4j.DocumentException;
import org.dom4j.Element;
import org.dom4j.io.SAXReader;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class StnDeviceCloudFileServiceImpl implements DeviceCloudFileFactoryService {

    @Autowired
    private IDeviceCloudFileService deviceCloudFileService;

    @Autowired
    private RemoteTransLangApi remoteTransLangApi;

    @Autowired
    private CloudFileShareComponent cloudFileShareComponent;

    @Override
    public DeviceCloudFile2VO getFileIds(AppShareDTO dto) throws DocumentException {
        DeviceCloudFile one = deviceCloudFileService.getOne(Wrappers.<DeviceCloudFile>lambdaQuery().eq(DeviceCloudFile::getFileId, dto.getFileId()));
        if (null == one) {
            throw new NotFoundException("文件不存在！");
        }

        List<TransLang> data = remoteTransLangApi.getAll().getData();

        Map<String, String> idToImg = data.stream().filter(item -> StringUtils.isNotBlank(item.getImg())).collect(Collectors.toMap(a -> a.getId().toString(), TransLang::getImg));
        Map<String, String> idToName = data.stream().filter(item -> StringUtils.isNotBlank(item.getLangNameZh())).collect(Collectors.toMap(a -> a.getId().toString(), TransLang::getLangNameZh));
        Map<String, String> idToCode = data.stream().filter(item -> StringUtils.isNotBlank(item.getLangNameEn())).collect(Collectors.toMap(a -> a.getId().toString(), TransLang::getLangNameEn));


        DeviceCloudFileVO deviceCloudFileVO = new DeviceCloudFileVO();
        deviceCloudFileVO.setText(convertList(OkUtil.instance(one.getTextUrl()).method(HttpMethod.GET).executeBytes(), dto.getIsDate()));
        deviceCloudFileVO.setVoiceUrl(cloudFileShareComponent.convert2WavAndUpload(one.getDeviceTag(), one.getVoiceUrl()));
        deviceCloudFileVO.setAsyncType(one.getAsyncType());
        deviceCloudFileVO.setNickName(one.getNickName());
        deviceCloudFileVO.setSourceId(one.getFromId());
        deviceCloudFileVO.setSourceName(idToName.get(one.getFromId() == null ? null : one.getFromId().toString()));
        deviceCloudFileVO.setSourceImg(idToImg.get(one.getFromId() == null ? null : one.getFromId().toString()));
        deviceCloudFileVO.setSourceCode(idToCode.get(one.getFromId() == null ? null : one.getFromId().toString()));
        deviceCloudFileVO.setTargetId(one.getToId());
        deviceCloudFileVO.setTargetName(idToName.get(one.getToId() == null ? null : one.getToId().toString()));
        deviceCloudFileVO.setTargetImg(idToImg.get(one.getToId() == null ? null : one.getToId().toString()));
        deviceCloudFileVO.setTargetCode(idToCode.get(one.getToId() == null ? null : one.getToId().toString()));
        deviceCloudFileVO.setFileId(one.getFileId());
        deviceCloudFileVO.setSize(FileUtil.addCompanyToString(one.getSize()));
        deviceCloudFileVO.setTime(one.getTime());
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
        return convertTXT(OkUtil.instance(one.getTextUrl()).method(HttpMethod.GET).executeBytes(), dto.getIsDate());
    }


    private String convertTXT(byte[] bytes, Boolean isDate) throws DocumentException {

        SAXReader reader = new SAXReader();
        Document document = reader.read(new ByteInputStream(bytes, bytes.length));
        Element rootElement = document.getRootElement();
        List<Element> dataList = rootElement.element("action").element("array").elements();
        String result = "";
        for (Element data : dataList) {
            STNShareModel atsShareModel = JSONObject.parseObject(data.getText(), STNShareModel.class);
            if (isDate) {
                Long time = atsShareModel.getTime();
                String date = DateUtil.date(time).toString();
                if (null != date) {
                    result = result.concat(date).concat("\n");
                }
            }
            String fromText = atsShareModel.getFromText();
            if (null != fromText) {
                result = result.concat(fromText).concat("\n");
            }
            String toText = atsShareModel.getToText();
            if (null != toText) {
                result = result.concat(toText).concat("\n");
            }
            result = result.concat("\n");
        }
        return result;
    }

    private List<ShareTextVO> convertList(byte[] bytes, Boolean isDate) throws DocumentException {
        List<ShareTextVO> result = new LinkedList<>();

        SAXReader reader = new SAXReader();
        Document document = reader.read(new ByteInputStream(bytes, bytes.length));
        Element rootElement = document.getRootElement();
        List<Element> dataList = rootElement.element("action").element("array").elements();
        ShareTextVO shareTextVO;
        for (Element data : dataList) {
            STNShareModel atsShareModel = JSONObject.parseObject(data.getText(), STNShareModel.class);
            shareTextVO = new ShareTextVO();
            if (isDate) {
                long time = atsShareModel.getTime();
                String date = DateUtil.date(time).toString();
                if (null != date) {
                    shareTextVO.setTime(date);
                }
            }
            String fromText = atsShareModel.getFromText();
            String toText = atsShareModel.getToText();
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
