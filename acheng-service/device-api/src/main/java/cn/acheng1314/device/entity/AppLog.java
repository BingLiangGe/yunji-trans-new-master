package cn.acheng1314.device.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * app版本更新记录表
 */
@EqualsAndHashCode(callSuper = true)
@Data
@TableName("t_app_log")
public class AppLog extends Model<AppLog> {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @TableField(value = "app_name")
    private String appName;

    @TableField(value = "app_type_id")
    private Integer appTypeId;

    @TableField(value = "region_id")
    private Integer regionId;

    @TableField(value = "is_beta")
    private Boolean isBeta;

    @TableField(value = "app_version")
    private Integer appVersion;

    @TableField(value = "url")
    private String url;

    @TableField(value = "device_type")
    private Integer deviceType;

    /**
     * 是否为强制更新
     */
    @TableField(value = "update_tag")
    private Boolean updateTag;

    @TableField(value = "is_company")
    private Boolean isCompany;

    @TableField(value = "app_version_name")
    private String appVersionName;

    @TableField(value = "remark")
    private String remark;

    @TableField(value = "create_time")
    private LocalDateTime createTime;

    @TableField(value = "update_time")
    private LocalDateTime updateTime;


}
