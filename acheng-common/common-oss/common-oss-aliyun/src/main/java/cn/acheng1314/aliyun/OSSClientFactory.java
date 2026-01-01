package cn.acheng1314.aliyun;

import acheng1314.cn.constants.AliYunConstants;
import cn.acheng1314.aliyun.enums.OSSBucketEnum;
import org.springframework.stereotype.Component;

import java.util.concurrent.ConcurrentHashMap;

@Component
public class OSSClientFactory {

    private static final ConcurrentHashMap<String, OSSClient> OSS_CLIENT_MAP = new ConcurrentHashMap<>();

    private volatile static OSSClientBuilder OSS_CLIENT_BUILDER;

    private OSSClientFactory() {
    }

    public static OSSClient getOSSClient(String sessionId) {
        return OSS_CLIENT_MAP.get(sessionId);
    }

    public static void createOss(OSSBucketEnum ossBucketEnum, String sessionId, String endpoint) {
        OSSClient ossClient = OSS_CLIENT_MAP.get(sessionId);
        if (ossClient == null) {
            //sessionId, AliYunConstants.accessKeyId, AliYunConstants.secretAccessKey
            ossClient = getOSSClientBuilder()
                    .accessKeyId(AliYunConstants.accessKeyId)
                    .accessKeySecret(AliYunConstants.secretAccessKey)
                    .endpoint(endpoint)
                    .bucket(ossBucketEnum)
                    .build();
            OSS_CLIENT_MAP.put(sessionId, ossClient);
        }
    }

    public static void remove(String sessionId) {
        if (OSS_CLIENT_MAP.get(sessionId) == null){
            OSS_CLIENT_MAP.remove(sessionId);
            return;
        }
        OSS_CLIENT_MAP.get(sessionId).shutDown();
        OSS_CLIENT_MAP.remove(sessionId);
    }

    private static OSSClientBuilder getOSSClientBuilder() {
        if (OSS_CLIENT_BUILDER == null) {
            OSS_CLIENT_BUILDER = new OSSClientBuilder();
        }
        return OSS_CLIENT_BUILDER;
    }
}
