package cn.acheng1314.device.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("t_device_push_msg")
public class DevicePushMsg extends Model<DevicePushMsg> {

    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField("device_tag")
    private String deviceTag;

    @TableField("region_id")
    private Integer regionId;

    @TableField("device_type_id")
    private Integer deviceTypeId;

    @TableField("title")
    private String title;

    @TableField("text")
    private String text;

    @TableField("status")
    private Integer status;

    @TableField("img_url")
    private String imgUrl;

    @TableField("business_type")
    private String businessType;

    @TableField("create_time")
    private LocalDateTime createTime;

    @TableField("update_time")
    private LocalDateTime updateTime;
}
