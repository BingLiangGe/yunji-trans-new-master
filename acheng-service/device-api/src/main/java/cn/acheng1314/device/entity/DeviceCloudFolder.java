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
@TableName("t_device_cloud_folder")
public class DeviceCloudFolder extends Model<DeviceCloudFolder> {

    @TableId(type = IdType.INPUT)
    private String id;

    @TableField("file_id")
    private String fileId;

    @TableField("name")
    private String name;

    @TableField("nick_name")
    private String nickName;

    @TableField("code")
    private String code;

    @TableField("parent_id")
    private String parentId;

    @TableField("device_tag")
    private String deviceTag;

    @TableField("user_id")
    private String userId;

    @TableField("region_id")
    private Integer regionId;

    //文件夹:0 文件:1
    @TableField("type")
    private Integer type;

    @TableField("size")
    private BigDecimal size;

    @TableField("img_url")
    private String imgUrl;

    @TableField("is_del")
    private Integer isDel;

    @TableField("resource")
    private String resource;

    @TableField("create_time")
    private LocalDateTime createTime;

    @TableField("update_time")
    private LocalDateTime updateTime;
}
