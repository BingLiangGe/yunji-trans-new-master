package cn.acheng1314.trans.mapper;

import cn.acheng1314.trans.entity.TransLangChannels;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.springframework.stereotype.Repository;

import java.util.List;


/**
 * @Title: 在对应的业务表中，查询语种与对应的翻译服务
 * @Author: X-TAN
 * @Date: 2020/4/9 20:40
 */
@Mapper
@Repository
public interface TransChannelsMapper {

    /**
     * 语种与对应的翻译服务，在对应的业务表中是否支持，如果存在则返回实体
     *
     * @param languageId 语种id
     * @param mode       服务类型
     * @param tableName  表名
     * @return
     */
    @Select("select ${mode} as languageCode, voice_name, gender, lang_id, lang_name_zh from ${tableName} where lang_id = #{languageId} and ${mode} != \"\" and ${mode} is not null")
    TransLangChannels getModel(@Param("languageId") Integer languageId, @Param("mode") String mode, @Param("tableName") String tableName);


    /**
     * 获取传入翻译通道的该传入翻译类型值非空的所有语言
     *
     * @param mode      服务类型
     * @param tableName 表名
     * @return
     */
    @Select("select lang_id, lang_name_zh from ${tableName} where ${mode} != \"\" and ${mode} is not null")
    List<TransLangChannels> getList(@Param("mode") String mode, @Param("tableName") String tableName);
}