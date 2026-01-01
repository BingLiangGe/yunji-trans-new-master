package cn.acheng1314.operator.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("t_cloud_manager_banner")
public class CloudManagerBanner extends Model<CloudManagerBanner> {

    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField("region_id")
    private Integer regionId;

    @TableField("device_type_id")
    private Integer deviceTypeId;

    //图片地址
    @TableField("img_url")
    private String imgUrl;

    //访问地址
    @TableField("api_url")
    private String apiUrl;

    //类型 VIP：会员服务 INDEX：首页
    @TableField("type")
    private String type;

    //前端跳转标记 ac:activit web:网页
    @TableField("action")
    private String action;

    //扩展字段 json
    @TableField("ext")
    private String ext;

    //排序值  从低到高
    @TableField("sort")
    private Integer sort;

    @TableField("create_time")
    private LocalDateTime createTime;

    @TableField("update_time")
    private LocalDateTime updateTime;
}
