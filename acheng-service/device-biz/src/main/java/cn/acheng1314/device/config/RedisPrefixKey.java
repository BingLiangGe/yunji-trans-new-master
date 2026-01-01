package cn.acheng1314.device.config;

public interface RedisPrefixKey {

    String DEVICE_TYPE_NAME_CACHE = "translation:device:type:cache:name";

    String DEVICE_WS_ONLINE_STATUS = "translation:online:device";

    String DEVICE_WANGYOU_CACHE = "translation:device:wangyou:config";

    String DEVICE_WANGYOU_EX_CACHE = "translation:device:wangyou:ex";

    String DEVICE_WANGYOU_USED_CACHE = "translation:device:wangyou:used";
}
