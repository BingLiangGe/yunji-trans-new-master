package cn.acheng1314.trans.cache;

import acheng1314.cn.exceptions.BusinessException;
import cn.acheng1314.trans.entity.TransChannel;
import cn.acheng1314.trans.mapper.TransChannelMapper;
import cn.acheng1314.trans.translation.common.constants.DBTableName;
import cn.acheng1314.trans.translation.common.constants.RedisPrefixKey;
import cn.acheng1314.trans.enums.TranslatorNameEnum;
import com.alibaba.fastjson.JSON;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * @Title: 渠道缓存（项目运行时加载）
 * @Author: X-TAN
 * @Date: 2020/4/13 14:34
 */
@Component
public class ChannelCache {

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @Autowired
    private TransChannelMapper transChannelMapper;

    /**
     * 翻译者枚举对应数据库channelId的内存缓存
     */
    private static final ConcurrentHashMap<TranslatorNameEnum, Integer> channelsEnumsKeyMap = new ConcurrentHashMap<>(1 << 4);

    /**
     * 数据库channelId对应翻译者枚举的内存缓存
     */
    private static final ConcurrentHashMap<Integer, TranslatorNameEnum> channelsIdsKeyMap = new ConcurrentHashMap<>(1 << 4);


    /**
     * 翻译者对应表名称的内存缓存/后续使用ehcache进行缓存
     */
    private static final ConcurrentHashMap<TranslatorNameEnum, String> channelDBNameMap = new ConcurrentHashMap<>(1 << 4);

    /**
     * 翻译者枚举对应翻译者详情
     */
    private static final ConcurrentHashMap<TranslatorNameEnum, TransChannel> channelsEntityMap = new ConcurrentHashMap<>(1 << 4);

    public void init() {
        channelsDataSourcesInit();
        channelDBNameDataSourcesInit();
    }

    /**
     * 获取异步转写创建转写任务请求方式
     *
     * @param translatorName
     * @return
     */
    public String getAAsrByteOrUrl(TranslatorNameEnum translatorName) {
        return channelsEntityMap().get(translatorName).getAasrByteOrUrl();
    }

    /**
     * 获取当前系统支持的aasr异步转写文件格式列表
     *
     * @return
     */
    public Set<String> getAAsrFormats() {
        Set<String> aAsrFormats = new HashSet<>();
        channelsEntityMap().values().stream()
                .filter(item -> StringUtils.isNotBlank(item.getAasrAudioFormat()))
                .map(item -> new HashSet<>(JSON.parseArray(item.getAasrAudioFormat())))
                .reduce((a, b) -> {
                    a.addAll(b);
                    return a;
                })
                .ifPresent(item -> aAsrFormats.addAll(item.stream().map(Object::toString).collect(Collectors.toSet())));
        return aAsrFormats;
    }

    /**
     * 获取传入翻译通道支持的aasr异步转写文件格式列表
     *
     * @param translatorName 翻译通道枚举值
     * @return
     */
    public Set<String> getAAsrFormats(TranslatorNameEnum translatorName) {
        TransChannel transChannel = channelsEntityMap().get(translatorName);
        if (StringUtils.isBlank(transChannel.getAasrAudioFormat())) return new HashSet<>();
        return JSON.parseArray(transChannel.getAasrAudioFormat()).stream()
                .map(Object::toString)
                .collect(Collectors.toSet());
    }


    /**
     * 获取数据库的channelId对应翻译者的枚举值
     *
     * @param channelId 服务源通道id
     * @return
     */
    public TranslatorNameEnum getChannel(Integer channelId) {
        return channelsIdsKeyMap().get(channelId);
    }

    /**
     * 获取翻译者对应数据库的channelId
     *
     * @param translatorName 服务源枚举值
     * @return
     */
    public Integer getChannel(TranslatorNameEnum translatorName) {
        return channelsEnumsKeyMap().get(translatorName);
    }

    /**
     * 获取channels的长度
     *
     * @return
     */
    public Integer getChannelsSize() {
        return Optional.of(channelsEnumsKeyMap.size())
                .filter(integer -> integer > 0)
                .orElseGet(() -> redisTemplate.opsForHash().size(RedisPrefixKey.channelsByEnumKey()).intValue());
    }

    /**
     * 获取服务源tts服务返回音频流的采样率
     *
     * @param translatorName 服务源枚举值
     * @return
     */
    public TransChannel getTransChannel(TranslatorNameEnum translatorName) {
        if (translatorName == null){
            return null;
        }
        return channelsEntityMap().get(translatorName);
    }

    /**
     * 获取服务源tts服务返回音频流的格式
     *
     * @param translatorName 服务源枚举值
     * @return
     */
    public void updateTransChannel(TranslatorNameEnum translatorName, TransChannel transChannel) {
        channelsEntityMap.put(translatorName, transChannel);
        redisTemplate.opsForHash().put(RedisPrefixKey.channelEntityByChannelEnumKey(), translatorName.name(), transChannel);
    }

    /**
     * 获取db名称
     *
     * @param translatorName 服务源枚举值
     * @return
     */
    public String getDBName(TranslatorNameEnum translatorName) {
        return Optional.ofNullable(channelDBNameMap.get(translatorName)).orElseGet(() -> {
            Object o = redisTemplate.opsForHash().get(RedisPrefixKey.channelDBNameMapKey(), translatorName.name());
            if (null != o) {
                channelDBNameMap.put(translatorName, o.toString());
                return o.toString();
            }
            throw new BusinessException("不存在翻译者：" + translatorName + "对应的表名资源");
        });
    }

    /**
     * 获取翻译者对应数据库channelId的资源Map
     * 枚举值为key的map
     *
     * @return
     */
    private Map<TranslatorNameEnum, Integer> channelsEnumsKeyMap() {
        return Optional.of(channelsEnumsKeyMap).orElseGet(() -> {
            Map<Object, Object> entries = redisTemplate.opsForHash().entries(RedisPrefixKey.channelsByEnumKey());
            if (null != entries && entries.size() > 0) {
                entries.forEach((k, v) -> channelsEnumsKeyMap.put(TranslatorNameEnum.getTranslatorName(k.toString()), (int) v));
                return channelsEnumsKeyMap;
            }
            throw new BusinessException("不存在翻译者对应数据库channelId的资源Map");
        });
    }

    /**
     * 获取翻译者对应数据库channelId的资源Map
     * 枚举值为key的map
     *
     * @return
     */
    private Map<Integer, TranslatorNameEnum> channelsIdsKeyMap() {
        return Optional.of(channelsIdsKeyMap).orElseGet(() -> {
            Map<Object, Object> entries = redisTemplate.opsForHash().entries(RedisPrefixKey.channelsByIdKey());
            if (null != entries && entries.size() > 0) {
                entries.forEach((k, v) -> channelsIdsKeyMap.put((int) v, TranslatorNameEnum.getTranslatorName(k.toString())));
                return channelsIdsKeyMap;
            }
            throw new BusinessException("不存在数据库channelId对应的翻译者资源Map");
        });
    }

    /**
     * 获取翻译者对应数据库channelId的资源Map
     * 枚举值为key的map
     *
     * @return
     */
    private Map<TranslatorNameEnum, TransChannel> channelsEntityMap() {
        return Optional.of(channelsEntityMap).orElseGet(() -> {
            Map<Object, Object> entries = redisTemplate.opsForHash().entries(RedisPrefixKey.channelEntityByChannelEnumKey());
            if (null != entries && entries.size() > 0) {
                entries.forEach((k, v) -> channelsEntityMap.put(TranslatorNameEnum.getTranslatorName(k.toString()), (TransChannel) v));
                return channelsEntityMap;
            }
            throw new BusinessException("不存在翻译者资源Map");
        });
    }

    /**
     * 渠道字典初始化
     */
    private void channelsDataSourcesInit() {
        //查询渠道字典
        List<TransChannel> transChannelsModels = transChannelMapper.selectList(null);
//
//        //默认渠道为云集
//        TransChannel channel = new TransChannel();
//        channel.setId(0);
//        channel.setChannelName("云集");
//        channel.setChannelCode("YUNJI");
//
//        transChannelsModels.add(channel);

        /**
         * 封装枚举为KEY的渠道字典表
         */
        Map<String, Integer> enumsKeyDBMap = transChannelsModels.stream().collect(Collectors.toMap(TransChannel::getChannelCode, TransChannel::getId));
        enumsKeyDBMap.forEach((k, v) -> channelsEnumsKeyMap.put(TranslatorNameEnum.getTranslatorName(k), v));
        String channelsByEnumKey = RedisPrefixKey.channelsByEnumKey();
        redisTemplate.delete(channelsByEnumKey);
        redisTemplate.opsForHash().putAll(channelsByEnumKey, enumsKeyDBMap);

        /**
         * 封装id为KEY的渠道字典表
         */
        Map<String, String> idsKeyDBMap = transChannelsModels.stream().collect(Collectors.toMap(model -> model.getId().toString(), TransChannel::getChannelCode));
        idsKeyDBMap.forEach((k, v) -> channelsIdsKeyMap.put(Integer.parseInt(k), TranslatorNameEnum.getTranslatorName(v)));
        String channelsByIdKey = RedisPrefixKey.channelsByIdKey();
        redisTemplate.delete(channelsByIdKey);
        redisTemplate.opsForHash().putAll(channelsByIdKey, idsKeyDBMap);

        /**
         * 封装枚举为KEY, TransChannel为VALUE的信息表
         */
        Map<String, TransChannel> channelsEntityDBMap = transChannelsModels.stream()
                .collect(Collectors.toMap(TransChannel::getChannelCode, transChannel -> transChannel));
        channelsEntityDBMap.forEach((k, v) -> channelsEntityMap.put(TranslatorNameEnum.getTranslatorName(k), v));
        String channelEntityByChannelEnumKey = RedisPrefixKey.channelEntityByChannelEnumKey();
        redisTemplate.delete(channelEntityByChannelEnumKey);
        redisTemplate.opsForHash().putAll(channelEntityByChannelEnumKey, channelsEntityDBMap);
    }

    /**
     * Translator与表名称对应的Map数据源
     *
     * @return
     */
    private void channelDBNameDataSourcesInit() {
        channelDBNameMap.put(TranslatorNameEnum.GOOGLE, DBTableName.TRANS_GOOGLE);
        channelDBNameMap.put(TranslatorNameEnum.BAIDU, DBTableName.TRANS_BAIDU);
        channelDBNameMap.put(TranslatorNameEnum.YOUDAO, DBTableName.TRANS_YOUDAO);
        channelDBNameMap.put(TranslatorNameEnum.NIU, DBTableName.TRANS_NIU);
        channelDBNameMap.put(TranslatorNameEnum.ALEFEN, DBTableName.TRANS_ALEFEN);
        channelDBNameMap.put(TranslatorNameEnum.MICROSOFT, DBTableName.TRANS_MICROSOFT);
        channelDBNameMap.put(TranslatorNameEnum.IFLYTEK, DBTableName.TRANS_IFLYTEK);
        channelDBNameMap.put(TranslatorNameEnum.ALIYUN, DBTableName.TRANS_ALIYUN);
        channelDBNameMap.put(TranslatorNameEnum.WANGYOU, DBTableName.TRANS_WANGYOU);
        Map<String, String> redisMap = new HashMap<>();
        channelDBNameMap.forEach((k, v) -> redisMap.put(k.name(), v));
        //翻译者对应数据库的表名称
        redisTemplate.opsForHash().putAll(RedisPrefixKey.channelDBNameMapKey(), redisMap);
    }
}
