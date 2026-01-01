package cn.acheng1314.multimedia.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@TableName(value = "t_device_resource")
@EqualsAndHashCode(callSuper = true)
public class DeviceResource extends Model<DeviceResource> {

    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    //渠道id
    @TableField(value = "region_id")
    private Integer regionId;

    //渠道id
    @TableField(value = "region_name")
    private String regionName;

    //资源标题
    @TableField(value = "title")
    private String title;

    //资源地址
    @TableField(value = "url")
    private String url;

    //资源类型 1=图片 2=视频 3=音频 4=apk
    @TableField(value = "type")
    private Integer type;

    //资源描述
    @TableField(value = "depict")
    private String depict;

    //首页标识
    @TableField(value = "home_tag")
    private Integer homeTag;

    //资源状态，0为下架，1为正常上架
    @TableField(value = "resource_status")
    private Integer resourceStatus;

    //排序值
    @TableField(value = "sort")
    private Integer sort;

    //审核者
    @TableField(value = "auth_id")
    private String authId;

    //审核状态 0=审核中 1=审核成功 2=审核失败
    @TableField(value = "auth_status")
    private Integer authStatus;

    @TableField(value = "create_time")
    private LocalDateTime createTime;

    @TableField(value = "update_time")
    private LocalDateTime updateTime;
}