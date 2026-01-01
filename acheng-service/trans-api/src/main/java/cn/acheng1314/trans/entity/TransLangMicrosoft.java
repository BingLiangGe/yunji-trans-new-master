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
@EqualsAndHashCode(callSuper = true)
@TableName(value = "t_trans_lang_microsoft")
public class TransLangMicrosoft extends Model<TransLangMicrosoft> implements Serializable {
    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField(value = "lang_name_zh")
    private String langNameZh;

    @TableField(value = "lang_name_en")
    private String langNameEn;

    @TableField(value = "lang_id")
    private Long langId;

    @TableField(value = "tt")
    private String tt;

    @TableField(value = "st")
    private String st;

    @TableField(value = "tts")
    private String tts;

    @TableField(value = "voice_name")
    private String voiceName;

    @TableField(value = "gender")
    private Integer gender;

    @JsonDeserialize(using = LocalDateTimeDeserializer.class)
    @JsonSerialize(using = LocalDateTimeSerializer.class)
    @TableField(value = "create_time")
    private LocalDateTime createTime;

    @JsonDeserialize(using = LocalDateTimeDeserializer.class)
    @JsonSerialize(using = LocalDateTimeSerializer.class)
    @TableField(value = "update_time")
    private LocalDateTime updateTime;


}