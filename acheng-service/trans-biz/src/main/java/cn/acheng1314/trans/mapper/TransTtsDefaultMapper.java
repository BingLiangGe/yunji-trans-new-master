package cn.acheng1314.trans.mapper;

import cn.acheng1314.trans.entity.TransDefault;
import cn.acheng1314.trans.entity.TransTtsDefault;
import cn.acheng1314.trans.translation.common.constants.RedisPackagePrefixKey;
import cn.acheng1314.trans.enums.TranslationModeEnum;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Repository;

/**
 * TT,TTS,ASR语种指定默认翻译通道配置表
 */
@Repository
public interface TransTtsDefaultMapper extends BaseMapper<TransTtsDefault> {

    /**
     * 查询是否有支持源语种与目标语种以及对应翻译服务的翻译渠道
     * {@link TranslationModeEnum}
     * 最后一个参数请传入对应枚举值的小写名称，TranslationMode.name.toLowerCase
     *
     * @param languageId 源语种Id
     * @param mode       翻译服务类型
     * @return
     */
//    @Cacheable(value = RedisPackagePrefixKey.DEFAULT_LANGUAGE)
    @Select("select id, ${mode}_tflag as channel_id from t_trans_tts_default where id = #{languageId} and ${mode}_tflag is not null")
    TransDefault queryDefaultLanguageSupport(@Param("languageId") Integer languageId, @Param("mode") String mode);

}