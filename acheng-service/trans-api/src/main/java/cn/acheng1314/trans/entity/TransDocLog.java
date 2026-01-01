package cn.acheng1314.trans.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import lombok.*;

import java.time.LocalDateTime;


/**
 * 翻译记录表-doc
 */
@EqualsAndHashCode(callSuper = true)
@TableName("t_trans_doc_log")
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TransDocLog extends Model<TransDocLog> {

    @TableId(value = "id", type = IdType.UUID)
    private String id;

    /**
     * 设备Id
     */
    @TableField(value = "device_id")
    private String deviceId;
    /**
     * ip
     */
    @TableField(value = "ip")
    private String ip;

    /**
     * 源语言ID
     */
    @TableField(value = "from_id")
    private Long fromId;

    /**
     * 目标语言id
     */
    @TableField(value = "to_id")
    private Long toId;

    /**
     * 翻译内容
     */
    @TableField(value = "content")
    private String content;

    /**
     * 翻译内容
     */
    @TableField(value = "result")
    private String result;

    /**
     * 翻译渠道ID，翻译源列表的自增ID
     */
    @TableField(value = "channel_id")
    private Long channelId;

    /**
     * 区域
     */
    @TableField(value = "region")
    private String region;

    @TableField(value = "status")
    private Integer status;

    @TableField(value = "time")
    private Long time;

    @TableField(value = "remark")
    private String remark;

    @TableField(value = "create_time")
    private LocalDateTime createTime;


    @TableField(value = "update_time")
    private LocalDateTime updateTime;

    @TableField(value = "seq")
    private String seq;
}
