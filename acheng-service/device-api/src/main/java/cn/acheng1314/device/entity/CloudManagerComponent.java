package cn.acheng1314.device.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("t_cloud_manager_component")
public class CloudManagerComponent extends Model<CloudManagerComponent> {

    @TableId(type = IdType.AUTO)
    private Integer id;

    @TableField("title")
    private String title;

    @TableField("img_url")
    private String imgUrl;

    @TableField("api_url")
    private String apiUrl;

    @TableField("region_id")
    private Integer regionId;

    @TableField("device_type_id")
    private Integer deviceTypeId;

    @TableField("type")
    private Integer type;

    //从低到高
    @TableField("sort")
    private Integer sort;

    //前段页面跳转标示
    @TableField("rout_tag")
    private String routTag;
//
//    @TableField("version")
//    private String version;

//    @TableField("system")
//    private String system;

    @TableField("create_time")
    private LocalDateTime createTime;

    @TableField("update_time")
    private LocalDateTime updateTime;

    @TableField("service_ids")
    private String serviceIds;

    @TableField("ability_ids")
    private String abilityIds;
}
