package cn.acheng1314.trans.mapper;

import cn.acheng1314.trans.entity.TransProperty;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * @Title: 服务源属性配置
 * @Author: X-TAN
 * @Date: 2020/4/9 20:40
 */
@Mapper
@Repository
public interface TransPropertyMapper extends BaseMapper<TransProperty> {

    @Select("select * from t_trans_property where expired_time > now() and status = 1")
    List<TransProperty> queryNotExpiredList();

}