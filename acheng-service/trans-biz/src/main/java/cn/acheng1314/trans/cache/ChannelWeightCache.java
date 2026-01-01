package cn.acheng1314.trans.cache;

import acheng1314.cn.exceptions.BusinessException;
import cn.acheng1314.trans.dto.TransWeightChangeDTO;
import cn.acheng1314.trans.translation.common.constants.RedisPrefixKey;
import cn.acheng1314.trans.enums.TranslationModeEnum;
import cn.acheng1314.trans.enums.TranslatorNameEnum;
import cn.acheng1314.trans.mapper.TransWeightMapper;
import cn.acheng1314.trans.entity.TransWeight;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ZSetOperations;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * @Title: 渠道权重缓存（项目启动时加载）
 * @Author: X-TAN
 * @Date: 2020/4/10 16:48
 */
@Component
public class ChannelWeightCache {

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @Autowired
    private TransWeightMapper weightRepository;

    @Autowired
    private ChannelCache channelCache;

    /**
     * 添加缓存
     */
    public void init() {
        //删除所有的权重
        Stream.of(TranslationModeEnum.values()).forEach(mode -> redisTemplate.delete(RedisPrefixKey.weightMapKey(mode)));

        //重新获取所有的权重
        Map<TranslationModeEnum, Map<TranslatorNameEnum, Integer>> weightDataSources = weightDataSources();

        //删除所有的权重
        Stream.of(TranslationModeEnum.values()).forEach(mode -> redisTemplate.delete(RedisPrefixKey.weightMapKey(mode)));

        //加载所有的权重
        //translator = t  weight = w
        weightDataSources.forEach((tk, tv) -> tv.forEach((wk, wv) -> redisTemplate.opsForZSet().add(RedisPrefixKey.weightMapKey(tk), wk.name(), wv)));
    }

    /**
     * 返回渠道权重排行榜
     *
     * @param mode 翻译类型
     * @return
     */
    public List<TranslatorNameEnum> getChannelWeightList(TranslationModeEnum mode) {
        Set<Object> range = redisTemplate.opsForZSet().range(RedisPrefixKey.weightMapKey(mode), 0, -1);
        List<TranslatorNameEnum> translatorNames = Optional.ofNullable(range)
                .orElseThrow(() -> new BusinessException("渠道权重排行榜不存在，请检查" + mode + "服务的渠道权重排行榜"))
                .stream()
                .map(item -> TranslatorNameEnum.getTranslatorName(item.toString()))
                .collect(Collectors.toList());
        //分数最高权重最大的优先
        //Collections.reverse(translatorNames);
        return translatorNames;
    }

    /**
     * 获取分数
     *
     * @param mode      服务类型
     * @param channelId 服务源通道id
     * @return
     */
    public Double score(TranslationModeEnum mode, Integer channelId) {
        return redisTemplate.opsForZSet().score(RedisPrefixKey.weightMapKey(mode), channelCache.getChannel(channelId));
    }

    /**
     * 修改权重
     *
     * @param mode    服务类型
     * @param weights key = channelId, value = score
     */
    public void updateScore(TranslationModeEnum mode, List<TransWeightChangeDTO.WeightListItem> weights) {
        Set<ZSetOperations.TypedTuple<Object>> zSet = new HashSet<>();
        weights.forEach(item -> zSet.add(new WeightsZSet(channelCache.getChannel(item.getChannelId()).name(), item.getWeight())));
        redisTemplate.opsForZSet().add(RedisPrefixKey.weightMapKey(mode), zSet);
    }

    /**
     * 修改权重时的校验
     *
     * @param mode    服务类型
     * @param weights 传入的即将覆盖当前权重列表的新列表
     * @return
     */
    public Boolean updateCheck(TranslationModeEnum mode, List<TransWeightChangeDTO.WeightListItem> weights) {
        //目前缓存中的列表
        List<TranslatorNameEnum> channelWeightList = getChannelWeightList(mode);
        long count = weights.stream()
                .filter(Objects::nonNull)
                .filter(item -> channelWeightList.contains(channelCache.getChannel(item.getChannelId())))
                .count();

        //校验数据一样返回true，保障数据的一致性
        if (weights.size() == count) {
            return Boolean.TRUE;
        }

        return Boolean.FALSE;
    }

    /**
     * 构建cache数据源
     *
     * @return
     */
    private Map<TranslationModeEnum, Map<TranslatorNameEnum, Integer>> weightDataSources() {
        //枚举渠道服务类型字典-key对应数据库的code值
        Map<String, TranslationModeEnum> translationModeToMap = Stream.of(TranslationModeEnum.values()).collect(Collectors.toMap(TranslationModeEnum::name, translation -> translation));
        //通过服务类型分组权重
        Map<String, List<TransWeight>> weightMap = weightRepository.selectList(null).stream().collect(Collectors.groupingBy(TransWeight::getTransType));
        //组成新数据结构
        Map<TranslationModeEnum, Map<TranslatorNameEnum, Integer>> result = new HashMap<>();
        weightMap.forEach((k, v) -> result.put(translationModeToMap.get(k), transWeightConvertToModel(v)));
        return result;
    }

    /**
     * 转换权重对象
     *
     * @param transWeights 数据库查询出的权重列表
     * @return
     */
    private Map<TranslatorNameEnum, Integer> transWeightConvertToModel(List<TransWeight> transWeights) {
        return transWeights.stream().collect(Collectors.toMap(transWeightModel -> channelCache.getChannel(transWeightModel.getChannelId()), TransWeight::getWeight));
    }

    /**
     * 批量覆盖权重列表
     */
    static class WeightsZSet implements ZSetOperations.TypedTuple<Object> {
        String id;
        double score;

        public WeightsZSet(String id, double score) {
            this.id = id;
            this.score = score;
        }

        @Override
        public String getValue() {
            return id;
        }

        @Override
        public Double getScore() {
            return score;
        }

        @Override
        public int compareTo(ZSetOperations.TypedTuple<Object> o) {
            WeightsZSet o1 = (WeightsZSet) o;
            return new Double(this.score).compareTo(Objects.requireNonNull(o1.getScore()));
        }
    }
}
