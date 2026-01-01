package cn.acheng1314.trans.entity;

import com.baomidou.mybatisplus.annotation.*;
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
@TableName(value = "t_trans_tts_default")
public class TransTtsDefault extends Model<TransTtsDefault> implements Serializable {

    @TableId(type = IdType.INPUT)
    private Integer id;

    @TableField(value = "lang_name_zh")
    private String langNameZh;

    @TableField(value = "lang_name_en")
    private String langNameEn;

    @TableField(value = "tt_tflag", updateStrategy = FieldStrategy.IGNORED)
    private Integer ttTflag;

    @TableField(value = "tts_tflag", updateStrategy = FieldStrategy.IGNORED)
    private Integer ttsTflag;

    @TableField(value = "asr_tflag", updateStrategy = FieldStrategy.IGNORED)
    private Integer asrTflag;

    @JsonDeserialize(using = LocalDateTimeDeserializer.class)
    @JsonSerialize(using = LocalDateTimeSerializer.class)
    @TableField(value = "create_time")
    private LocalDateTime createTime;

    @JsonDeserialize(using = LocalDateTimeDeserializer.class)
    @JsonSerialize(using = LocalDateTimeSerializer.class)
    @TableField(value = "update_time")
    private LocalDateTime updateTime;


}