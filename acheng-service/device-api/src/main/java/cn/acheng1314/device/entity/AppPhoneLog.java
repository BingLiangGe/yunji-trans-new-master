package cn.acheng1314.device.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("t_app_phone_log")
public class AppPhoneLog extends Model<AppPhoneLog> {

    @TableId(type = IdType.AUTO)
    private Integer id;

    @TableField("version")
    private String version;

    @TableField("version_code")
    private Integer versionCode;

    @TableField("url")
    private String url;

    @TableField("update_text")
    private String updateText;

    @TableField("terminal_type")
    private String terminalType;

    @TableField("is_company")
    private Integer isCompany;

    @TableField("update_tag")
    private Integer updateTag;

    @TableField("create_time")
    private LocalDateTime createTime;

    @TableField("update_time")
    private LocalDateTime updateTime;

}
