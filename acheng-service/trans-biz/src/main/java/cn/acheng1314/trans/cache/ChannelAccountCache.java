package cn.acheng1314.trans.cache;

import cn.acheng1314.trans.translation.common.constants.RedisPrefixKey;
import cn.acheng1314.trans.enums.TranslationModeEnum;
import cn.acheng1314.trans.enums.TranslatorNameEnum;
import cn.acheng1314.trans.translation.common.model.params.*;
import cn.acheng1314.trans.mapper.TransPropertyMapper;
import cn.acheng1314.trans.entity.TransProperty;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @Title: 渠道账号配置参数缓存配置加载类（项目启动时加载）
 * @Author: X-TAN
 * @Date: 2020/4/10 19:11
 */
@Component
public class ChannelAccountCache {

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @Autowired
    private TransPropertyMapper transPropertyMapper;

    @Autowired
    private ChannelCache channelCache;

    /**
     * 构建渠道账号cache数据源
     * 构建渠道账号限流计数器cache数据源
     * 参数加载
     */
    public void init() {
        //查询配置
        List<TransProperty> transProperties = transPropertyMapper.selectList(Wrappers.<TransProperty>lambdaQuery().eq(TransProperty::getStatus, Boolean.TRUE));
        //根据翻译渠道id分组服务源列表
        Map<Integer, List<TransProperty>> channels = transProperties.stream().collect(Collectors.groupingBy(TransProperty::getChannelId));
        //遍历根据翻译渠道id分组的服务源列表 -> 根据服务类型分组 -> 添加缓存
        channels.forEach((k, v) -> //k = channelId
                groupByMode(v).forEach((mk, mv) -> // mk = TranslationMode
                        addCache(channelCache.getChannel(k), mk, mv)));
    }

    /**
     * 获取配置参数列表
     *
     * @param translatorName 服务源枚举值
     * @param mode           服务类型
     * @return
     */
    public List<ChannelParams> channelParamsList(TranslatorNameEnum translatorName, TranslationModeEnum mode) {
        List<ChannelParams> channelParams = new ArrayList<>();
        redisTemplate
                .opsForHash()
                .entries(RedisPrefixKey.channelAccountMapKey(translatorName, mode))
                .forEach((key, value) -> {
                    ChannelParams params = (ChannelParams) value;
                    params.setId(Integer.parseInt(key.toString()));
                    channelParams.add(params);
                });
        return channelParams;
    }

    /**
     * 获取一份默认的配置参数
     *
     * @param translatorName 服务源枚举值
     * @param mode           服务类型
     * @return
     */
    public ChannelParams defaultChannelParams(TranslatorNameEnum translatorName, TranslationModeEnum mode) {
        return (ChannelParams) redisTemplate.opsForHash()
                .values(RedisPrefixKey.channelAccountMapKey(translatorName, mode))
                .get(0);
    }

    /**
     * 请求数减一
     *
     * @param translatorName 翻译者
     * @param mode           翻译类型
     * @param paramsId       参数id
     */
    public void requestDecrement(TranslatorNameEnum translatorName, TranslationModeEnum mode, Integer paramsId) {
        redisTemplate.opsForHash().increment(RedisPrefixKey.channelAccountLimitNumMapKey(translatorName, mode), paramsId, -1);
    }

    /**
     * 根据服务类型分组服务源列表
     *
     * @param properties 服务源配置列表
     */
    private Map<String, List<TransProperty>> groupByMode(List<TransProperty> properties) {
        return properties.stream().collect(Collectors.groupingBy(TransProperty::getName));
    }

    /**
     * 添加缓存
     *
     * @param translatorName 翻译渠道枚举
     * @param mode           翻译服务类型
     * @param properties     服务源配置列表
     */
    private void addCache(TranslatorNameEnum translatorName, String mode, List<TransProperty> properties) {
        Map<String, ChannelParams> stringChannelParamsMap = channelAccountsConvert(translatorName, properties);
        //添加账号缓存
        String channelAccountMapKey = RedisPrefixKey.channelAccountMapKey(translatorName, TranslationModeEnum.getTranslationMode(mode));
        redisTemplate.delete(channelAccountMapKey);
        redisTemplate.opsForHash().putAll(channelAccountMapKey, stringChannelParamsMap);
        //添加账号限流缓存
        String channelAccountLimitNumMapKey = RedisPrefixKey.channelAccountLimitNumMapKey(translatorName, TranslationModeEnum.getTranslationMode(mode));
        redisTemplate.delete(channelAccountLimitNumMapKey);
        redisTemplate.opsForHash().putAll(channelAccountLimitNumMapKey, channelAccountsLimitConvert(stringChannelParamsMap));
    }

    /**
     * 账号参数加载内部参数封装接口
     *
     * @param translator      翻译者
     * @param transProperties 账号参数列表
     * @return
     */
    private Map<String, ChannelParams> channelAccountsConvert(TranslatorNameEnum translator, List<TransProperty> transProperties) {
        //key=channelId
        Map<String, ChannelParams> accountsLimitMap = new HashMap<>();
        transProperties.forEach(item -> accountsLimitMap.put(item.getId().toString(), ChannelParamsAdapter.convertParams(item, translator)));
        return accountsLimitMap;
    }


    /**
     * 账号限流计数器加载内部参数封装接口
     *
     * @param accountsMap 账号列表map
     * @return
     */
    private Map<String, Integer> channelAccountsLimitConvert(Map<String, ChannelParams> accountsMap) {
        Map<String, Integer> accountsLimitMap = new HashMap<>();
        accountsMap.keySet().forEach(item -> accountsLimitMap.put(item, 0));
        return accountsLimitMap;
    }

}
