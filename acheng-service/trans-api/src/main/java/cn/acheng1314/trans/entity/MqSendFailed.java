package cn.acheng1314.trans.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Builder
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_mq_send_failed")
public class MqSendFailed extends Model<MqSendFailed> {

    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField("action")
    private String action;

    @TableField("tag")
    private String tag;

    @TableField("message")
    private String message;

    @TableField("times")
    private int times;

    @TableField("create_time")
    private LocalDateTime createTime;

    @TableField("update_time")
    private LocalDateTime updateTime;
}
