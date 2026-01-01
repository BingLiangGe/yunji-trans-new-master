package cn.acheng1314.trans.translation.common.constants;

import cn.acheng1314.trans.entity.TransLangChannels;
import cn.acheng1314.trans.enums.ActionEnum;
import cn.acheng1314.trans.enums.TranslationModeEnum;
import cn.acheng1314.trans.enums.TranslatorNameEnum;
import cn.acheng1314.trans.enums.WebSocketServerEnum;
import org.springframework.boot.autoconfigure.cache.CacheProperties;

/**
 * @Title: Redis的key前缀常量
 * @Author: X-TAN
 * @Date: 2020/4/10 18:42
 */
public class RedisPrefixKey {


    /**
     * 渠道CODE与数据库id对应的缓存map
     * key = TranslatorName, value = mysql_id
     * Map{[key = GOOGLE, value = 1],[key = BAIDU, value = 2]....}
     *
     * @return
     */
    public static String channelsByEnumKey() {
        return RedisPackagePrefixKey.CHANNELS_BASE.concat("channelsByEnumMap");
    }

    /**
     * 渠道CODE与数据库id对应的缓存map
     * key = TranslatorName, value = mysql_id
     * Map{[key = GOOGLE, value = 1],[key = BAIDU, value = 2]....}
     *
     * @return
     */
    public static String channelsByIdKey() {
        return RedisPackagePrefixKey.CHANNELS_BASE.concat("channelsByIdMap");
    }

    /**
     * 渠道CODE与数据库表名称
     * package channels:
     * (cache K-V)
     * channelDBName -> map{[key = GOOGLE, value = t_trans_lang_google],[key = NIU, value = t_trans_lang_niu]....}
     *
     * @return
     */
    public static String channelDBNameMapKey() {
        return RedisPackagePrefixKey.CHANNELS_BASE.concat("channelDBNameMap");
    }

    /**
     * 渠道CODE与TTS返回音频采样率对应的缓存map
     * key = TranslatorName, value = TransChannel.class
     * Map{[key = GOOGLE, value = {GOOGLE.entity}],[key = BAIDU, value = {BAIDU.entity}]....}
     *
     * @return
     */
    public static String channelEntityByChannelEnumKey() {
        return RedisPackagePrefixKey.CHANNELS_BASE.concat("channelEntityByChannelEnumMap");
    }

    /**
     * 设备编号与渠道id的map集合
     * package channels:
     * (cache K-V)
     * channelDBName -> map{[key = deviceTag, value = 1],[key = deviceTag, value = 2]....}
     *
     * @return
     */
    public static String deviceRegionMapKey() {
        return RedisPackagePrefixKey.REGION_BIND_CHANNEL.concat("deviceRegionMap");
    }

    /**
     * 渠道id与翻译通道枚举值的map集合
     * package channels:
     * (cache K-V)
     * channelDBName -> map{[key = 1, value = GOOGLE],[key = 2, value = NIU]....}
     *
     * @return
     */
    public static String regionChannelKey() {
        return RedisPackagePrefixKey.REGION_BIND_CHANNEL.concat("regionBindChannelMap");
    }

    /**
     * 渠道id对应名称map集合
     * 同步修改
     *
     * @return
     * @see cn.acheng1314.region.config.RedisPrefixKey
     */
    public static String regionNameCacheKey() {
        return RedisPackagePrefixKey.REGION_CACHE.concat("name");
    }

    /**
     * 设备类型id对应名称map集合
     * 同步修改
     *
     * @return
     * @see cn.acheng1314.device.config.RedisPrefixKey
     */
    public static String deviceTypeNameCacheKey() {
        return RedisPackagePrefixKey.DEVICE_TYPE_CACHE.concat("name");
    }

    /**
     * 缓存渠道权重的key
     * package weight:
     * (cache K-V)
     * TT -> zSet{[key = GOOGLE, score = 1],[key = NIU, score = 2]....}
     * TTS -> zSet{[key = GOOGLE, score = 1],[key = NIU, score = 2]....}
     * ASR -> zSet{[key = GOOGLE, score = 1],[key = NIU, score = 2]....}
     *
     * @param mode 翻译服务类型
     */
    public static String weightMapKey(TranslationModeEnum mode) {
        return RedisPackagePrefixKey.WEIGHT.concat(mode.name());
    }

    /**
     * 渠道token
     *
     * @param translator
     * @param key        对应渠道登录接口的参数配置字符串拼接
     *                   如果是秘钥登录则key = 秘钥 如果是账号密码登录 key = username+password
     * @return
     */
    public static String channelTokens(TranslatorNameEnum translator, String key) {
        return RedisPackagePrefixKey.CHANNELS_TOKEN.concat(translator.name()).concat(":").concat(key);
    }

    /**
     * 当该数据源中不存在，所需要的语种需要去遍历搜索是否具有支持该服务的语种
     * (cache K-V) dbTableName -> map
     * (map K-V) languageId -> {@link TransLangChannels}
     * 该服务支持的热点语种
     *
     * @param mode 翻译服务类型
     * @return
     */
    public static String channelLanguageMapKey(TranslationModeEnum mode, String dbTableName) {
        return RedisPackagePrefixKey.CHANNELS_LANGUAGE.concat(mode.name()).concat(":").concat(dbTableName);
    }

    /**
     * 账号资源MapKey
     *
     * @param translator 翻译者Mapkey
     * @return
     */
    public static String channelAccountMapKey(TranslatorNameEnum translator, TranslationModeEnum mode) {
        return RedisPackagePrefixKey.ACCOUNTS.concat(mode.name()).concat(":").concat(translator.name());
    }

    /**
     * 账号请求数量记录RedisMapKey
     *
     * @param translator 翻译者
     * @param mode       翻译服务类型
     * @return
     */
    public static String channelAccountLimitNumMapKey(TranslatorNameEnum translator, TranslationModeEnum mode) {
        return RedisPackagePrefixKey.ACCOUNTS_LIMIT.concat(mode.name()).concat(":").concat(translator.name());
    }

    /**
     * 通道服务预热时限MapKey
     *
     * @param mode 翻译服务类型
     * @return
     */
    public static String preheatTimeMapKey(TranslationModeEnum mode) {
        return RedisPackagePrefixKey.PREHEAT_TIME.concat(mode.name());
    }

    /**
     * 预热服务的数据MapKey
     *
     * @param mode 翻译服务类型
     * @return
     */
    public static String warmUpDataMapKey(TranslationModeEnum mode) {
        return RedisPackagePrefixKey.WARM_UP_DATA.concat(mode.name());
    }

    /**
     * 渠道是否已经预热的标记RedisKey
     *
     * @param mode 翻译服务类型
     * @return
     */
    public static String isPreheatedKey(TranslatorNameEnum translatorName, TranslationModeEnum mode, Integer sourceLanguageId) {
        return RedisPackagePrefixKey.PREHEATED.concat(mode.name()).concat(":").concat(translatorName.name().concat(":").concat(sourceLanguageId.toString()));
    }

    /**
     * 是否开启语种指定默认翻译通道
     *
     * @return
     */
    public static String defaultElectionEnabledKey() {
        return RedisPackagePrefixKey.LANGUAGE.concat("defaultElectionEnabled");
    }

    /**
     * 指定实时转写翻译通道
     *
     * @return
     */
    public static String realTimeTransferTranslatorKey() {
        return RedisPackagePrefixKey.BASE_PACKAGE.concat("realTimeTransferTranslator");
    }

    /**
     * 语言排行榜翻译类型key
     *
     * @param typeEnum
     * @return
     */
    public static String langTopTypeKey(WebSocketServerEnum typeEnum) {
        return RedisPackagePrefixKey.LANG.concat(typeEnum.name());
    }


    /**
     * 语言排行榜翻译类型key
     *
     * @param typeEnum
     * @return
     */
    public static String langTopTypeKey(WebSocketServerEnum typeEnum, String countryCode) {
        return RedisPackagePrefixKey.LANG.concat(typeEnum.name()).concat(":").concat(countryCode);
    }

    /**
     * 国家语言排行榜
     *
     * @param typeEnum
     * @return
     */
    public static String langTopCountryKey(WebSocketServerEnum typeEnum) {
        return langTopTypeKey(typeEnum).concat(":country");
    }

    /**
     * 语言排行榜城市翻译类型key
     *
     * @param typeEnum
     * @return
     */
    public static String cityLangTopTypeKey(WebSocketServerEnum typeEnum, String countryCode) {
        return RedisPackagePrefixKey.CITY_LANG.concat(typeEnum.name()).concat(":").concat(countryCode);
    }

    /**
     * 服务与数据库缓存
     *
     * @return
     */
    public static String serverKey() {
        return RedisPackagePrefixKey.SERVER.concat("index");
    }

    /**
     * 设备号与ws缓存ID对应Hash表key
     *
     * @return
     */
    public static String sessionMapKey() {
        return RedisPackagePrefixKey.BASE_PACKAGE.concat("session");
    }

    public static String deviceSessionMapKey(String deviceTag){
        return RedisPackagePrefixKey.BASE_PACKAGE.concat("deviceSession:").concat(deviceTag);
    }


    /**
     * 系统缓存code
     * @return
     */
    public static String systemCodeNameKey(){
        return RedisPackagePrefixKey.SYSTEM_CODE_CACHE.concat("name");
    }

    /**
     * 会员翻译次数记录
     * @return
     */
    public static String vipTransTimesKey(String deviceTag){
        return RedisPackagePrefixKey.VIP_TRANS.concat("times:").concat(deviceTag);
    }

    public static String getOnlineDevice(){
        return RedisPackagePrefixKey.ONLINE_CACHE;
    }

    /**
     * 网优配置缓存
     * @return
     */
    public static String getWangYouConfig(){
        return RedisPackagePrefixKey.WANGYOU_CONFIG_CACHE.concat("config");
    }

    /**
     * 网优已用配置
     * @return
     */
    public static String getWangYouUsedConfig(){
        return RedisPackagePrefixKey.WANGYOU_CONFIG_CACHE.concat("used");
    }

    /**
     * 临时配置
     * @return
     */
    public static String getWangYouTemporaryConfig(){
        return RedisPackagePrefixKey.WANGYOU_CONFIG_CACHE.concat("temporary");
    }

    /**
     * 会议录音转写状态
     * @param key
     * @return
     */
    public static String getVideoAsyncStatus(String key){
        return RedisPackagePrefixKey.BASE_PACKAGE.concat("video:status:").concat(key);
    }

    /**
     * 会议录音转写文件大小
     * @param key
     * @return
     */
    public static String getVideoAsyncFileSize(String key){
        return RedisPackagePrefixKey.BASE_PACKAGE.concat("video:fileSize:").concat(key);
    }

    /**
     * P2P ACK未确认消息 key
     * @param device
     * @return
     */
    public static String getP2pMessageNotConfirmKey(String device){
        return RedisPackagePrefixKey.P2P_MESSAGE_NOT_CONFIRM.concat(":").concat(device);
    }

    /**
     * 获取p2p消息重试次数key
     * @param seq
     * @return
     */
    public static String getP2pMessageRetryKey(String seq){
        return RedisPackagePrefixKey.P2P_MESSAGE_RETRY_COUNT.concat(":").concat(seq);
    }

}
