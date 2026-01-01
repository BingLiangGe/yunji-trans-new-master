package cn.acheng1314.trans.translation.common.constants;

/**
 * @Title: Redis的包名key常量
 * @Author: X-TAN
 * @Date: 2020/4/8 18:42
 */
public interface RedisPackagePrefixKey {
    /**
     * 项目父包
     */
    String BASE_PACKAGE = "translation:";
    /**
     * 语言支持缓存包
     */
    String LANGUAGE = BASE_PACKAGE.concat("language:");

    /**
     * 默认语言支持缓存包
     */
    String DEFAULT_LANGUAGE = "translation:language:default";

    /**
     * 权重支持缓存
     */
    String WEIGHT = BASE_PACKAGE.concat("weight:");

    /**
     * 翻译渠道父包
     */
    String CHANNELS = BASE_PACKAGE.concat("channels:");

    /**
     * 翻译通道认证token刷新包
     */
    String CHANNELS_TOKEN = BASE_PACKAGE.concat("tokens:");

    /**
     * 翻译通道基本缓存包
     */
    String CHANNELS_BASE = CHANNELS.concat("base:");

    /**
     * 翻译通道语种包
     */
    String CHANNELS_LANGUAGE = LANGUAGE.concat("channels:");
    /**
     * 翻译通道账号
     */
    String ACCOUNTS = CHANNELS.concat("accounts:");

    /**
     * 翻译通道请求计数
     */
    String ACCOUNTS_LIMIT = CHANNELS.concat("accounts_limit:");

    /**
     * 渠道绑定的翻译通道列表
     */
    String REGION_BIND_CHANNEL = CHANNELS.concat("regionBindChannel:");

    /**
     * 渠道缓存
     */
    String REGION_CACHE = BASE_PACKAGE.concat("region:cache:");

    /**
     * 设备类型缓存
     */
    String DEVICE_TYPE_CACHE = BASE_PACKAGE.concat("device:type:cache:");

    /**
     * 服务源有效期过期key包
     */
    String PROPERTY_EXPIRED = "translation:property_expired:";

    /**
     * 服务预热
     */
    String WARM_UP = BASE_PACKAGE.concat("warmUp:");

    /**
     * 通道服务是否已经预热
     */
    String PREHEATED = WARM_UP.concat("preheated:");

    /**
     * 通道服务预热时限
     */
    String PREHEAT_TIME = WARM_UP.concat("preheatTime:");

    /**
     * 预热服务的数据
     */
    String WARM_UP_DATA = WARM_UP.concat("data:");

    /**
     * ip扩展数据
     */
    String BASE_IP_EXTENDS = BASE_PACKAGE.concat("ip:extends:");

    /**
     * 翻译用户数据
     */
    String USERS = BASE_IP_EXTENDS.concat("users:");

    /**
     * 当前在线用户数量
     */
    String ONLINE = USERS.concat("online");

    /**
     * 国家当前在线排行榜（省）
     */
    String COUNTRY = BASE_IP_EXTENDS.concat("online:country:");

    /**
     * 国家当前在线排行榜（市）
     */
    String CITY = BASE_IP_EXTENDS.concat("online:city:");

    /**
     * 国家最大在线（省）
     */
    String MAX_COUNTRY = BASE_IP_EXTENDS.concat("max:country:");

    /**
     * 国家在线排行榜（市）
     */
    String MAX_CITY = BASE_IP_EXTENDS.concat("max:city:");

    /**
     * 语言在线排行榜
     */
    String LANG = BASE_IP_EXTENDS.concat("top:lang:");

    /**
     * 城市语言排行榜
     */
    String CITY_LANG = BASE_IP_EXTENDS.concat("top:city:lang:");

    /**
     * 服务类型
     */
    String SERVER = BASE_PACKAGE.concat("server:");


//    String IP_UNKNOWN = BASE_IP_EXTENDS.concat("unknown");

    /**
     * 系统code缓存
     */
    String SYSTEM_CODE_CACHE = BASE_PACKAGE.concat("system:code:cache");

    /**
     * 会员缓存
     */
    String VIP_TRANS = BASE_PACKAGE.concat("vip:");

    /**
     * 在线
     */
    String ONLINE_CACHE = BASE_PACKAGE.concat("online:device");

    /**
     * 网优配置缓存
     */
    String WANGYOU_CONFIG_CACHE = BASE_PACKAGE.concat("wangyou:");

    /**
     * P2P 未通过 ACK确认的消息
     */
    String P2P_MESSAGE_NOT_CONFIRM =BASE_PACKAGE.concat("p2p:not:confirm");

    /**
     * 用于记录P2P消息重试次数
     */
    String P2P_MESSAGE_RETRY_COUNT=BASE_PACKAGE.concat("p2p:retry");
}
