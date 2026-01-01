package cn.acheng1314.trans.mapper;

import cn.acheng1314.trans.entity.TransWeight;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.*;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * @Title: 权重
 * @Author: X-TAN
 * @Date: 2020/4/9 20:40
 */
@Mapper
@Repository
public interface TransWeightMapper extends BaseMapper<TransWeight> {

    @Select("select id from t_trans_weight where trans_type = #{transType} and channel_id = #{channelId}")
    Integer queryWeight(@Param("transType") String transType, @Param("channelId") Integer channelId);

    @Delete("delete from t_trans_weight where channel_id = #{channelId} and trans_type = #{transType}")
    void del(@Param("channelId") Integer channelId, @Param("transType") String transType);

    @Select("select weight from t_trans_weight where trans_type = #{transType}")
    List<Integer> weightsByTransType(@Param("transType") String transType);
}
