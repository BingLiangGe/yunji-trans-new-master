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
@TableName(value = "t_trans_no_support")
public class TransNoSupport extends Model<TransNoSupport> implements Serializable {
    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField(value = "tflag")
    private Long tflag;

    @TableField(value = "tflag_name")
    private String tflagName;

    @TableField(value = "area_code")
    private String areaCode;

    @TableField(value = "action_type")
    private String actionType;

    @TableField(value = "is_support")
    private Integer isSupport;

    @TableField(value = "create_time")
    private LocalDateTime createTime;


    @TableField(value = "update_time")
    private LocalDateTime updateTime;


}