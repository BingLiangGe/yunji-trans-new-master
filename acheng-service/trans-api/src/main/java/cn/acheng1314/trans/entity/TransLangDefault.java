package cn.acheng1314.trans.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.datatype.jsr310.deser.LocalDateTimeDeserializer;
import com.fasterxml.jackson.datatype.jsr310.ser.LocalDateTimeSerializer;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode
@TableName(value = "t_trans_lang_default")
public class TransLangDefault extends Model<TransLangDefault> implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField(value = "from_lang_id")
    private Long fromLangId;

    @TableField(value = "from_lang_name_zh")
    private String fromLangNameZh;

    @TableField(value = "from_lang_code")
    private String fromLangCode;

    @TableField(value = "to_lang_id")
    private Long toLangId;

    @TableField(value = "to_lang_name_zh")
    private String toLangNameZh;

    @TableField(value = "to_lang_code")
    private String toLangCode;

    @TableField(value = "avg_time")
    private Long avgTime;

    @TableField(value = "tflag")
    private Long tflag;

    @TableField(value = "is_support")
    private Integer isSupport;

    @TableField(value = "region_code")
    private String regionCode;

    @JsonDeserialize(using = LocalDateTimeDeserializer.class)
    @JsonSerialize(using = LocalDateTimeSerializer.class)
    @TableField(value = "create_time")
    private LocalDateTime createTime;

    @JsonDeserialize(using = LocalDateTimeDeserializer.class)
    @JsonSerialize(using = LocalDateTimeSerializer.class)
    @TableField(value = "update_time")
    private LocalDateTime updateTime;


}