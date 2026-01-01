package cn.acheng1314.device.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 灰度更新关联表，app更新id和设备tag
 *
 * @author cheng
 */
@EqualsAndHashCode(callSuper = true)
@Data
@TableName("t_app_log_device_tag")
public class AppLogDeviceTag extends Model<AppLogDeviceTag> {

    @TableField("app_log_id")
    private Long appLogId;

    @TableField("device_tag")
    private String deviceTag;

}
