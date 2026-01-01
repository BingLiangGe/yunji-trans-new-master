package cn.acheng1314.device.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("t_device_cloud_file")
public class DeviceCloudFile extends Model<DeviceCloudFile> {

    @TableId(type = IdType.INPUT)
    private String fileId;

    @TableField("device_tag")
    private String deviceTag;

    @TableField("user_id")
    private String userId;

    @TableField("region_id")
    private Integer regionId;

    @TableField("nick_name")
    private String nickName;

    @TableField("name")
    private String name;

    @TableField("text")
    private String text;

    @TableField("voice_url")
    private String voiceUrl;

    @TableField("text_url")
    private String textUrl;

    @TableField("business_type")
    private String businessType;

    @TableField("from_id")
    private Integer fromId;

    @TableField("to_id")
    private Integer toId;

    @TableField("size")
    private BigDecimal size;

    @TableField("time")
    private BigDecimal time;

    @TableField("file_type")
    private String fileType;

    //文档归类
    @TableField("classify")
    private String classify;

    @TableField("async_type")
    private String asyncType;

    @TableField("async_file_key")
    private String asyncFileKey;

    @TableField("async_folder")
    private String asyncFolder;

    @TableField("task_no")
    private String taskNo;

    @TableField("is_del")
    private Integer isDel;

    @TableField("version")
    private Integer version;

    @TableField("resource")
    private String resource;

    @TableField("create_time")
    private LocalDateTime createTime;

    @TableField("update_time")
    private LocalDateTime updateTime;
}
