package cn.acheng1314.device.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@EqualsAndHashCode(callSuper = true)
@Data
@TableName("t_device_sdk_version")
public class DeviceSdkVersion extends Model<DeviceSdkVersion> {

    /**
     * 自增主键
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 渠道id
     */
    @TableField("region_id")
    private Integer regionId;

    /**
     * 版本号
     */
    @TableField("version")
    private String version;

    /**
     * 秘钥
     */
    @TableField("v_key")
    private String vKey;

    /**
     * 秘钥动态码组
     */
    @TableField("key_location_group")
    private String keyLocationGroup;

    /**
     * aes秘钥组
     */
    @TableField("aes_group")
    private String aesGroup;

    /**
     * 创建时间
     */
    @TableField("create_time")
    private LocalDateTime createTime;

    /**
     * 修改时间
     */
    @TableField("update_time")
    private LocalDateTime updateTime;

}
