package cn.acheng1314.trans.components;

import acheng1314.cn.exceptions.BusinessException;
import acheng1314.cn.util.okhttp.HttpMethod;
import acheng1314.cn.util.okhttp.OkUtil;
import acheng1314.cn.util.okhttp.utils.ByteInputStream;
import cn.acheng1314.aliyun.OSSClient;
import cn.acheng1314.aliyun.enums.OSSYunJiSpeechFolderEnum;
import cn.acheng1314.aliyun.model.OSSUrlGetRequestParams;
import cn.acheng1314.trans.enums.TranslationModeEnum;
import cn.acheng1314.trans.enums.TranslatorNameEnum;
import cn.acheng1314.trans.enums.VideoAsyncStatusEnum;
import cn.acheng1314.trans.translation.common.constants.RedisPrefixKey;
import cn.acheng1314.trans.translation.common.model.ChannelResponseModel;
import cn.acheng1314.trans.translation.common.model.basics.TranslateRequestModel;
import cn.acheng1314.trans.translation.transfer.AsyncTransfer;
import cn.acheng1314.trans.vo.AsyncTransferItemVO;
import cn.acheng1314.trans.websoket.v2.component.BaseComponentV2;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.dom4j.Document;
import org.dom4j.DocumentHelper;
import org.dom4j.Element;
import org.dom4j.io.SAXReader;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

@Slf4j
@Component
public class VideoAsyncTransComponent {

    @Autowired
    private AsyncTransfer asyncTransfer;

    @Autowired
    private BaseComponentV2 baseComponentV2;

    @Autowired
    private RedisTemplate<String, String> redisTemplate;

    private static final int PAGE_SIZE = 20;

    public ByteArrayInputStream asyncTrans(String deviceTag, String orderNo, String userAccount, Integer langId, TranslatorNameEnum translatorName, String ossFile) {

        String asyncStatusKey = RedisPrefixKey.getVideoAsyncStatus(userAccount + "_" + orderNo + "_" + langId);
        List<AsyncTransferItemVO> transferItem;
        try {

            byte[] file = OkUtil.instance(ossFile)
                    .method(HttpMethod.GET)
                    .executeBytes();
            transferItem = asyncTransfer.transfer(deviceTag, langId, file, null, 0);

            log.info("文件转写完成,文件大小{}", transferItem.size());

            //创建xml文件
            int remainder = transferItem.size() % PAGE_SIZE;
            int page = transferItem.size() / PAGE_SIZE;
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

            byte[] xmlBytes = document.asXML().getBytes(StandardCharsets.UTF_8);

            int xmlSize = xmlBytes.length / 1024;

            if (xmlBytes.length % 1024 != 0){
                xmlSize = xmlSize + 1;
            }

            redisTemplate.opsForValue().set(RedisPrefixKey.getVideoAsyncFileSize(userAccount + "_" + orderNo + "_" + langId), xmlSize+"");

            return new ByteArrayInputStream(xmlBytes);
        } catch (Exception e) {
            redisTemplate.opsForValue().set(asyncStatusKey, VideoAsyncStatusEnum.FAIL.name());
            log.error("录音转写失败,手机号:{}", userAccount, e);
            throw new BusinessException("创建录音转写失败");
        }
    }

    public ByteArrayInputStream asyncSubTrans(String orderNo, String ossUrl, Integer sourceLangId, Integer targetLangId, String deviceTag, String userAccount){

        String asyncStatusKey = RedisPrefixKey.getVideoAsyncStatus(userAccount + "_" + orderNo + "_" + targetLangId);

        try {

            byte[] file = OkUtil.instance(ossUrl).method(HttpMethod.GET).executeBytes();


            SAXReader reader = new SAXReader();
            Document document = reader.read(new ByteInputStream(file, file.length));

            ChannelResponseModel translate;

            Element rootElement = document.getRootElement();
            List<Element> dataList = rootElement.element("action").element("array").elements();
            for (Element data : dataList) {
                AsyncTransferItemVO vo = JSONObject.parseObject(data.getText(), AsyncTransferItemVO.class);
                //记录原目标语言，这里变为tt源语言
                String fromText = vo.getToText();
                TranslateRequestModel request = baseComponentV2.getTranslatorRequest("0:0:0:0", deviceTag,
                        System.currentTimeMillis() + deviceTag,
                        sourceLangId,
                        targetLangId,
                        null)
                        .toBuilder()
                        .translationMode(TranslationModeEnum.TT)
                        .data(fromText)
                        .build();
                translate = baseComponentV2.translate(request);
                vo.setToText(translate.getText() == null ? "" : translate.getText());
                vo.setFromText(fromText);
                vo.setFrom(targetLangId);
                data.setText(JSONObject.toJSONString(vo));

            }

            byte[] fileBytes = document.asXML().getBytes(StandardCharsets.UTF_8);

            int fileSize = fileBytes.length / 1024;

            if (fileBytes.length % 1024 != 0){
                fileSize = fileSize + 1;
            }

            redisTemplate.opsForValue().set(RedisPrefixKey.getVideoAsyncFileSize(userAccount + "_" + orderNo + "_" + targetLangId), fileSize+"");

            return new ByteArrayInputStream(fileBytes);
        }catch (Exception e){
            redisTemplate.opsForValue().set(asyncStatusKey, VideoAsyncStatusEnum.FAIL.name());
            log.error("录音转写失败,手机号:{}", userAccount, e);
            throw new BusinessException("创建录音转写失败");
        }
    }

}
