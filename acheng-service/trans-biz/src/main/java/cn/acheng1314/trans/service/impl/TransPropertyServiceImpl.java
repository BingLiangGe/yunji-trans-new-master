package cn.acheng1314.trans.service.impl;

import cn.acheng1314.trans.cache.ChannelAccountCache;
import cn.acheng1314.trans.cache.ChannelCache;
import cn.acheng1314.trans.cache.token.AuthTokenCache;
import cn.acheng1314.trans.dto.TransPropertyPageDTO;
import cn.acheng1314.trans.entity.TransProperty;
import cn.acheng1314.trans.entity.TransWeight;
import cn.acheng1314.trans.enums.TranslationModeEnum;
import cn.acheng1314.trans.enums.TranslatorNameEnum;
import cn.acheng1314.trans.mapper.TransPropertyMapper;
import cn.acheng1314.trans.mapper.TransWeightMapper;
import cn.acheng1314.trans.service.ITransPropertyService;
import cn.acheng1314.trans.translation.common.constants.RedisPrefixKey;
import cn.acheng1314.trans.translation.common.model.params.BaiDuParams;
import cn.acheng1314.trans.translation.common.model.params.ChannelParamsAdapter;
import cn.acheng1314.trans.translation.common.model.params.MicrosoftParams;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
public class TransPropertyServiceImpl implements ITransPropertyService {

    @Autowired
    private TransPropertyMapper transPropertyMapper;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @Autowired
    private TransWeightMapper transWeightMapper;

    @Autowired
    private ChannelCache channelCache;

    @Autowired
    private ChannelAccountCache channelAccountCache;

    @Override
    public TransProperty selectById(Integer id) {
        return transPropertyMapper.selectById(id);
    }

    @Override
    public void add(TransProperty model) {
        //优先添加入库
        transPropertyMapper.insert(model);

        //如果是正常启用状态则添加进缓存，正常运行
        if (Boolean.TRUE.equals(model.getStatus())) {
            addAndUpdateByStatusIsTrue(model);
        }
    }

    @Override
    public void update(TransProperty model) {
        TransProperty oldProperty = transPropertyMapper.selectById(model.getId());
        //优先更改数据库
        transPropertyMapper.updateById(model);

        //获取账号缓存key
        TranslatorNameEnum translatorName = channelCache.getChannel(model.getChannelId());
        String channelAccountMapKey = RedisPrefixKey.channelAccountMapKey(translatorName, TranslationModeEnum.getTranslationMode(model.getName()));
        Boolean hasKey = redisTemplate.hasKey(channelAccountMapKey);

        //从正常到禁用
        if (Boolean.FALSE.equals(model.getStatus()) && Boolean.TRUE.equals(hasKey)) {
            //删除缓存
            delAndUpdateByStatusIsFalse(model);
            return;
        }

        //从禁用到启用
        else if (Boolean.TRUE.equals(model.getStatus()) && Boolean.FALSE.equals(hasKey)) {
            //新增缓存
            addAndUpdateByStatusIsTrue(model);
            return;
        }

        //运行正常状态修改参数
        if (Boolean.TRUE.equals(model.getStatus())) {
            //修改对应账号配置缓存内容
            redisTemplate.opsForHash().put(channelAccountMapKey, model.getId().toString(), Objects.requireNonNull(ChannelParamsAdapter.getChannelParams(translatorName, model.getData())));
        }
        Stream.of(TranslatorNameEnum.values()).forEach(item -> {
            String tokenKey = getTokenKey(item, oldProperty);
            if (StringUtils.isNotBlank(tokenKey)) {
                redisTemplate.delete(RedisPrefixKey.channelTokens(item, tokenKey));
            }
        });
        AuthTokenCache.tokenMap.clear();
    }

    private String getTokenKey(TranslatorNameEnum translator, TransProperty property) {
        switch (translator) {
            case BAIDU:
                return JSON.parseObject(property.getData(), BaiDuParams.class).getTokenKey();
            case MICROSOFT:
                return JSON.parseObject(property.getData(), MicrosoftParams.class).getTokenKey();
            default:
                return "noAuth";
        }
    }


    @Override
    public void deleteById(Integer id) {
        TransProperty model = transPropertyMapper.selectById(id);
        transPropertyMapper.deleteById(id);
        delAndUpdateByStatusIsFalse(model);
    }

    @Override
    public IPage<TransProperty> pageList(TransPropertyPageDTO dto) {
        return transPropertyMapper.selectPage(new Page<>(dto.getPageNum(), dto.getPageSize()),
                Wrappers.<TransProperty>lambdaQuery()
                        .eq(StringUtils.isNotBlank(dto.getName()), TransProperty::getName, dto.getName())
                        .eq(dto.getChannelId() != null, TransProperty::getChannelId, dto.getChannelId())
                        .eq(dto.getStatus() != null, TransProperty::getStatus, dto.getStatus())
                        .ge(dto.getExpiredTimeEnd() != null && dto.getExpiredTimeStart() != null, TransProperty::getExpiredTime, dto.getExpiredTimeStart())
                        .lt(dto.getExpiredTimeEnd() != null && dto.getExpiredTimeStart() != null, TransProperty::getExpiredTime, dto.getExpiredTimeEnd())
                        .orderByDesc(TransProperty::getName)
        );
    }

    @Override
    public List<TransProperty> queryNotExpiredList() {
        return transPropertyMapper.queryNotExpiredList();
    }

    /**
     * 新增服务源或者启用服务源
     * 缓存设定
     *
     * @param model
     */
    private void addAndUpdateByStatusIsTrue(TransProperty model) {
        //添加账号缓存
        TranslatorNameEnum translatorName = channelCache.getChannel(model.getChannelId());
        String channelAccountMapKey = RedisPrefixKey.channelAccountMapKey(translatorName, TranslationModeEnum.getTranslationMode(model.getName()));
        redisTemplate.opsForHash().put(channelAccountMapKey, model.getId().toString(), Objects.requireNonNull(ChannelParamsAdapter.getChannelParams(translatorName, model.getData())));

        //添加账号限流计数器缓存
        String channelAccountLimitNumMapKey = RedisPrefixKey.channelAccountLimitNumMapKey(translatorName, TranslationModeEnum.getTranslationMode(model.getName()));
        redisTemplate.opsForHash().put(channelAccountLimitNumMapKey, model.getId().toString(), 0);

        //该渠道未被配置进入权重列表中的时候，在配置该翻译渠道的参数时加入进权重列表
        String weightMapKey = RedisPrefixKey.weightMapKey(TranslationModeEnum.getTranslationMode(model.getName()));
        if (null == redisTemplate.opsForZSet().score(weightMapKey, translatorName.name())) {
            //如果数据库不存在该权重值则添加该权重值
            if (null == transWeightMapper.queryWeight(model.getName(), model.getChannelId())) {
                Integer weight = getWeight(model.getName());
                redisTemplate.opsForZSet().add(weightMapKey, translatorName, weight);
                transWeightMapper.insert(TransWeight.builder()
                        .channelId(model.getChannelId())
                        .transType(model.getName())
                        .weight(weight)
                        .build());
            }
        }
    }

    /**
     * 删除服务源或者禁用服务源
     * 缓存设定
     *
     * @param model
     */
    private void delAndUpdateByStatusIsFalse(TransProperty model) {
        //删除账号缓存
        TranslatorNameEnum translatorName = channelCache.getChannel(model.getChannelId());
        String channelAccountMapKey = RedisPrefixKey.channelAccountMapKey(translatorName, TranslationModeEnum.getTranslationMode(model.getName()));
        redisTemplate.opsForHash().delete(channelAccountMapKey, model.getId().toString());

        //删除账号限流缓存
        String channelAccountLimitNumMapKey = RedisPrefixKey.channelAccountLimitNumMapKey(translatorName, TranslationModeEnum.getTranslationMode(model.getName()));
        redisTemplate.opsForHash().delete(channelAccountLimitNumMapKey, model.getId().toString());

        //是否还存在同类型的其他账号，如果存在则不删除权重列表中的翻译渠道
        Long count = redisTemplate.opsForHash().size(channelAccountLimitNumMapKey);

        //如果该渠道在权重列表中的时候，删除该条权重
        String weightMapKey = RedisPrefixKey.weightMapKey(TranslationModeEnum.getTranslationMode(model.getName()));
        if (count < 1) {
            transWeightMapper.del(model.getChannelId(), model.getName());
            redisTemplate.opsForZSet().remove(weightMapKey, translatorName.name());
        }
    }

    /**
     * 给翻译渠道第一次添加权重值
     *
     * @param transType
     * @return
     */
    private Integer getWeight(String transType) {
        Map<Integer, Integer> collect = transWeightMapper.weightsByTransType(transType).stream().collect(Collectors.toMap(Integer::intValue, Integer::intValue));
        for (int i = 1; i <= channelCache.getChannelsSize(); i++) {
            if (!collect.containsKey(i)) {
                return i;
            }
        }
        return 1;
    }
}
