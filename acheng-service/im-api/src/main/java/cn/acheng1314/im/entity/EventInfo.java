package cn.acheng1314.im.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 事件字典表
 */
@EqualsAndHashCode(callSuper = true)
@Data
@TableName("t_im_event_info")
public class EventInfo extends Model<EventInfo> implements Serializable {

    /**
     * 事件标识
     */
    @TableField(value = "sender")
    private String event_code;

    /**
     * 事件描述
     */
    @TableField(value = "event_name")
    private String eventName;

    /**
     * 创建时间
     */
    @TableField(value = "create_time")
    private LocalDateTime createTime;

}
