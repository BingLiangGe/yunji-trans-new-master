package cn.acheng1314.trans.translation.common.model.params;

import cn.acheng1314.trans.entity.TransProperty;
import cn.acheng1314.trans.enums.TranslationModeEnum;
import cn.acheng1314.trans.enums.TranslatorNameEnum;
import com.alibaba.fastjson.JSON;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * @Title:
 * @Author: X-TAN
 * @Date: 2020/6/12 20:40
 */
public class ChannelParamsAdapter {

    /**
     * 转换json数据为详细的实体
     *
     * @param translator 翻译者
     * @param data       转换参数
     * @return
     */
    public static ChannelParams getChannelParams(TranslatorNameEnum translator, String data) {
        switch (translator) {
            case MICROSOFT:
                return JSON.parseObject(data, MicrosoftParams.class);
            case GOOGLE:
                return JSON.parseObject(data, GoogleParams.class);
            case NIU:
                return JSON.parseObject(data, NiuParams.class);
            case ALEFEN:
                return JSON.parseObject(data, AleFenParams.class);
            case BAIDU:
                return JSON.parseObject(data, BaiDuParams.class);
            case YOUDAO:
                return JSON.parseObject(data, YouDaoParams.class);
            case IFLYTEK:
                return JSON.parseObject(data, IflytekParams.class);
            case ALIYUN:
                return JSON.parseObject(data, AliYunParams.class);
            case WANGYOU:
                return JSON.parseObject(data, WangYouParams.class);
        }
        return null;
    }

    /**
     * 账号参数从数据库查询出来后，转换为详细的子类配置参数再返回
     *
     * @param translator 翻译者
     * @param mode       翻译类型
     * @return
     */
    public static List<String> getChannelParamsKeys(TranslatorNameEnum translator, TranslationModeEnum mode) {
        switch (translator) {
            case MICROSOFT:
                return microsoftParams(mode);
            case GOOGLE:
                return entityToMap(GoogleParams.class);
            case NIU:
                return entityToMap(NiuParams.class);
            case ALEFEN:
                return entityToMap(AleFenParams.class);
            case BAIDU:
                return baiduParams(mode);
            case YOUDAO:
                return entityToMap(YouDaoParams.class);
            case IFLYTEK:
                return entityToMap(IflytekParams.class);
            case ALIYUN:
                return entityToMap(AliYunParams.class);
            case WANGYOU:
                return entityToMap(WangYouParams.class);
        }
        return new ArrayList<>();
    }

    /**
     * 账号参数从数据库查询出来后，转换为详细的子类配置参数再返回
     *
     * @param property   数据库服务源参数实体
     * @param translator 服务源枚举
     * @return
     */
    public static ChannelParams convertParams(TransProperty property, TranslatorNameEnum translator) {
        switch (translator) {
            case MICROSOFT:
                return JSON.parseObject(property.getData(), MicrosoftParams.class);
            case GOOGLE:
                return JSON.parseObject(property.getData(), GoogleParams.class);
            case NIU:
                return JSON.parseObject(property.getData(), NiuParams.class);
            case ALEFEN:
                return JSON.parseObject(property.getData(), AleFenParams.class);
            case BAIDU:
                return JSON.parseObject(property.getData(), BaiDuParams.class);
            case YOUDAO:
                return JSON.parseObject(property.getData(), YouDaoParams.class);
            case IFLYTEK:
                return JSON.parseObject(property.getData(), IflytekParams.class);
            case ALIYUN:
                return JSON.parseObject(property.getData(), AliYunParams.class);
            case WANGYOU:
                return JSON.parseObject(property.getData(), WangYouParams.class);
        }
        return null;
    }


    /**
     * 微软参数校验
     *
     * @param mode
     * @return
     */
    private static List<String> microsoftParams(TranslationModeEnum mode) {
        List<String> list = new ArrayList<>();
        switch (mode) {
            case TT:
                list.add("host");
                list.add("subscriptionKey");
                break;
            case ASR:
                list.add("region");
                list.add("speechSubscriptionKey");
                break;
            case TTS:
                list.add("host");
                list.add("authHost");
                list.add("speechSubscriptionKey");
                break;
        }
        return list;
    }

    private static List<String> baiduParams(TranslationModeEnum mode) {
        List<String> list = new ArrayList<>();
        switch (mode) {
            case TT:
                list.add("host");
                list.add("appId");
                list.add("securityKey");
                break;
            case TTS:
                list.add("host");
                list.add("authHost");
                list.add("apiKey");
                list.add("securityKey");
                break;
        }
        return list;
    }

    /**
     * 利用反射将实体字段转换成Map
     *
     * @param obj
     * @return map
     */
    private static List<String> entityToMap(Class<?> obj) {
        return Stream.of(obj.getDeclaredFields()).map(Field::getName).collect(Collectors.toList());
    }

}
