package cn.acheng1314.device.factory.impl;

import acheng1314.cn.exceptions.NotFoundException;
import acheng1314.cn.util.okhttp.HttpMethod;
import acheng1314.cn.util.okhttp.OkUtil;
import acheng1314.cn.util.okhttp.utils.ByteInputStream;
import acheng1314.cn.util.okhttp.utils.FileUtil;
import cn.acheng1314.device.dto.AppShareDTO;
import cn.acheng1314.device.dto.share.ASRShareModel;
import cn.acheng1314.device.entity.DeviceCloudFile;
import cn.acheng1314.device.factory.DeviceCloudFileFactoryService;
import cn.acheng1314.device.service.IDeviceCloudFileService;
import cn.acheng1314.device.service.IDeviceService;
import cn.acheng1314.device.vo.DeviceCloudFile2VO;
import cn.acheng1314.device.vo.DeviceCloudFileVO;
import cn.acheng1314.device.vo.ShareTextVO;
import cn.acheng1314.region.feign.RemoteProviderApi;
import cn.acheng1314.trans.entity.TransLang;
import cn.acheng1314.trans.feign.RemoteTransLangApi;
import cn.hutool.core.date.DateUtil;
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
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class AsrDeviceCloudFileServiceImpl implements DeviceCloudFileFactoryService {

    @Autowired
    private IDeviceCloudFileService deviceCloudFileService;

    @Autowired
    private RemoteTransLangApi remoteTransLangApi;

    @Autowired
    private IDeviceService deviceService;

    @Autowired
    private RemoteProviderApi remoteProviderApi;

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
        deviceCloudFileVO.setVoiceUrl(cloudFileShareComponent.convert2WavAndUpload(one.getDeviceTag(), one.getVoiceUrl()));
        deviceCloudFileVO.setNickName(one.getNickName());
        deviceCloudFileVO.setText(convertList(OkUtil.instance(one.getTextUrl()).method(HttpMethod.GET).executeBytes(), dto.getIsDate()));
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
        //获取源语言文本
        return convertTXT(OkUtil.instance(one.getTextUrl()).method(HttpMethod.GET).executeBytes(), dto.getIsDate());
    }

    private String convertTXT(byte[] bytes, Boolean isDate) throws DocumentException {
        SAXReader reader = new SAXReader();
        Document document = reader.read(new ByteInputStream(bytes, bytes.length));
        Element rootElement = document.getRootElement();
        List<Element> dataList = rootElement.element("action").element("array").elements();
        String result = "";
        for (Element data : dataList) {
            ASRShareModel asrShareModel = JSONObject.parseObject(data.getText(), ASRShareModel.class);
            if (isDate) {
                Long time = asrShareModel.getTime();
                if (time != null) {
                    String date = DateUtil.date(time).toString();
                    if (StringUtil.isNotEmpty(date)) {
                        result = result.concat(date).concat("\n");
                    }
                }
            }
            String content = asrShareModel.getContent();
            if (StringUtil.isNotEmpty(content)) {
                result = result.concat(content).concat("\n");
            }
            result = result.concat("\n");
        }
        return result;
    }

    private List<ShareTextVO> convertList(byte[] bytes, Boolean isDate) throws DocumentException {
        LinkedList<ShareTextVO> result = new LinkedList<>();
        ShareTextVO shareTextVO;
        SAXReader reader = new SAXReader();
        Document document = reader.read(new ByteInputStream(bytes, bytes.length));
        Element rootElement = document.getRootElement();
        List<Element> dataList = rootElement.element("action").element("array").elements();
        for (Element data : dataList) {
            ASRShareModel asrShareModel = JSONObject.parseObject(data.getText(), ASRShareModel.class);
            shareTextVO = new ShareTextVO();
            if (isDate) {
                Long time = asrShareModel.getTime();
                if (time != null) {
                    String date = DateUtil.date(time).toString();
                    if (StringUtil.isNotEmpty(date)) {
                        shareTextVO.setTime(date);
                    }
                }
            }
            String content = asrShareModel.getContent();
            if (StringUtil.isNotEmpty(content)) {
                shareTextVO.setText(content);
            }
            shareTextVO.setEnd(Boolean.TRUE);
            result.add(shareTextVO);
        }
        return result;
    }


    public static void main(String[] args) throws FileNotFoundException, DocumentException {
        byte[] bytes = FileUtil.file2byte("/Users/apple/云集会议/STN.xml");

//        byte[] bytes = OkUtil.instance("/Users/apple/云集会议/ATS.xml").method(HttpMethod.GET).executeBytes();
        SAXReader reader = new SAXReader();

        Document document = reader.read(new ByteInputStream(bytes, bytes.length));

//        String now = DateUtil.now();
        Element rootElement = document.getRootElement();
        List<Element> dataList = rootElement.elements();
        String result = "";
        for (Element data : dataList) {
            List<Element> beans = data.elements();
            for (Element bean : beans) {
//                String fromText = bean.element("fromText").getText();
                Long time = Long.parseLong(bean.attributeValue("time"));
                String date = DateUtil.date(time).toString();
                if (null != date) {
                    result = result.concat(date).concat("\n");
                }
                String fromText = bean.attributeValue("fromText");
                if (null != fromText) {
                    result = result.concat(fromText).concat("\n");
                }
                String toText = bean.attributeValue("toText");
                if (null != toText) {
                    result = result.concat(toText).concat("\n");
                }
                result = result.concat("\n");
            }
        }

        FileUtil.bytes2File(result.getBytes(StandardCharsets.UTF_8), "/Users/apple/云集会议/5.txt");
    }
}
