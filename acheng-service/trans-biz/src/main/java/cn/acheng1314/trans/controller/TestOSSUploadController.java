package cn.acheng1314.trans.controller;

import acheng1314.cn.constants.AliYunConstants;
import acheng1314.cn.enums.AudioFormatEnum;
import acheng1314.cn.util.SnowFlake;
import acheng1314.cn.util.okhttp.HttpMethod;
import acheng1314.cn.util.okhttp.OkUtil;
import cn.acheng1314.aliyun.OSSClient;
import cn.acheng1314.aliyun.enums.OSSBucketEnum;
import cn.acheng1314.aliyun.enums.OSSYunJiSpeechFolderEnum;
import cn.acheng1314.aliyun.model.OSSUrlGetRequestParams;
import cn.acheng1314.device.dto.GetDeviceByTagDTO;
import cn.acheng1314.device.entity.Device;
import cn.acheng1314.device.feign.RemoteDeviceApi;
import cn.acheng1314.region.dto.GetRegionDTO;
import cn.acheng1314.region.feign.RemoteProviderApi;
import cn.acheng1314.region.vo.ServiceProviderVO;
import com.aliyun.oss.ClientException;
import com.aliyun.oss.common.auth.HmacSHA256Signature;
import com.aliyun.oss.common.auth.ServiceSignature;
import com.aliyun.oss.common.comm.RequestMessage;
import com.aliyun.oss.common.utils.HttpHeaders;
import com.aliyun.oss.internal.OSSHeaders;
import com.aliyun.oss.internal.SignParameters;
import com.aliyun.oss.internal.SignUtils;
import com.aliyun.oss.internal.SignV2Utils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.Base64Utils;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import javax.crypto.Mac;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import javax.servlet.ServletInputStream;
import javax.servlet.http.HttpServletRequest;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.util.*;

import static com.aliyun.oss.common.utils.CodingUtils.assertTrue;

@Slf4j
@RequestMapping("test/oss")
@RestController
public class TestOSSUploadController {

    @Autowired
    private RemoteDeviceApi remoteDeviceApi;

    @Autowired
    private RemoteProviderApi remoteProviderApi;

    private static final String NEW_LINE = "\n";
    private static final String MAC_NAME = "HmacSHA1";
    private static final String ENCODING = "UTF-8";

    @RequestMapping("upload")
    public Object upload(String deviceTag, HttpServletRequest request, MultipartFile file) throws Exception {

        long start = System.currentTimeMillis();
        Device device = remoteDeviceApi.getDeviceByTag(GetDeviceByTagDTO.builder().deviceTag(deviceTag).build()).getData();
        ServiceProviderVO providerVO = remoteProviderApi.getProviderByRegionId(GetRegionDTO.builder().regionId(device.getRegionId()).build()).getData();


        providerVO.setOss("http://oss-accelerate.aliyuncs.com");
        long startConnect = System.currentTimeMillis();
        OSSClient ossClient = OSSClient.Builder(OSSBucketEnum.YJ_SPEECH_HK, providerVO.getOss());
        log.info("测试阿里云连接时间，链接区域{}", providerVO.getOss());
        long connectOSS = System.currentTimeMillis();
        String key = String.format("%s_%d.%s", AudioFormatEnum.PCM.getValue(), SnowFlake.nextId(), AudioFormatEnum.PCM.getValue());
        long startUpload = System.currentTimeMillis();
        String url = ossClient
                .put(OSSYunJiSpeechFolderEnum.VOICE_ASR, key, file.getInputStream())
                .url(OSSUrlGetRequestParams.builder()
                        .folder(OSSYunJiSpeechFolderEnum.VOICE_ASR)
                        .key(key)
                        .build());
        long endUpload = System.currentTimeMillis();

        String host = OSSBucketEnum.YJ_SPEECH_HK.getName().concat("." + providerVO.getOss()).replace("http://", "");
        RequestMessage requestMessage = new RequestMessage(OSSBucketEnum.YJ_SPEECH_HK.getName(), key);
        requestMessage.setMethod(com.aliyun.oss.HttpMethod.PUT);
//        long expires = System.currentTimeMillis();
//        String sign = buildSignature(AliYunConstants.secretAccessKey, HttpMethod.PUT.name(), "/" + OSSBucketEnum.YJ_SPEECH_HK.getName(), requestMessage, expires);
//        String sign = getSign(AliYunConstants.secretAccessKey
//                , expires + (60 * 1000)
//                , "/yunji-speech-hk/?acl");
//                , "/" + OSSBucketEnum.YJ_SPEECH_HK.getName() + "/" + OSSYunJiSpeechFolderEnum.VOICE_TTS);

//        SignUtils.buildCanonicalString();
//        String bucketName = OSSBucketEnum.YJ_SPEECH_HK.getName();
//        String canonicalResource = "/" + bucketName + (key != null ? "/" + key : "");
//        String canonicalString = SignUtils.buildCanonicalString(HttpMethod.PUT.name(), canonicalResource, requestMessage,
//                expiresString);
        Calendar calendar = Calendar.getInstance();
        SimpleDateFormat sdf = new SimpleDateFormat("EEE, dd MMM yyyy HH:mm:ss 'GMT'", Locale.US);
        sdf.setTimeZone(TimeZone.getTimeZone("GMT")); // 设置时区为GMT
        String string = sdf.format(calendar.getTime());
        System.out.println(string);


        String sign = "PUT\n" +
                "\n" +
                "application/octet-stream; charset=utf-8\n" +
                string +
                "\n" +
                "/yunji-speech-hk/" + key;
        String signature = ServiceSignature.create().computeSignature(AliYunConstants.secretAccessKey, sign);

        long startUrl = System.currentTimeMillis();
        String execute = OkUtil.instance("http://" + host + "/" + key)
                .method(HttpMethod.PUT)
                .header("Authorization", "OSS " + AliYunConstants.accessKeyId + ":" + signature)
                .header("Date", string)
                .body(file.getBytes())
                .execute();
        long endUrl = System.currentTimeMillis();

        System.out.println("http上传完毕:" + execute);


        Map<String, Object> map = new LinkedHashMap<>();
        map.put("收到请求", start);
        map.put("开始连接oss", startConnect);
        map.put("连接oss结束", connectOSS);
        map.put("开始上传", startUpload);
        map.put("结束上传", endUpload);
        map.put("http上传开始", startUrl);
        map.put("http上传结束", endUrl);
        return map;
    }

}
