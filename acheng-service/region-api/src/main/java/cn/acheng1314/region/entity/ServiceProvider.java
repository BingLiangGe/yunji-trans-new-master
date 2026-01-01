package cn.acheng1314.region.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 服务商信息
 *
 * @author yunji01
 */
@EqualsAndHashCode(callSuper = true)
@Data
@TableName("t_service_provider")
public class ServiceProvider extends Model<ServiceProvider> {

    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 服务商名称
     */
    @TableField(value = "name")
    private String name;

    /**
     * 服务商描述
     */
    @TableField(value = "remark")
    private String remark;

    /**
     * 服务商地址
     */
    @TableField(value = "url")
    private String url;

    /**
     * ws链接地址
     */
    @TableField(value = "ws")
    private String ws;

    /**
     * 服务商oss地址
     */
    @TableField(value = "oss")
    private String oss;

    /**
     * 创建时间
     */
    @TableField(value = "create_time")
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    @TableField(value = "update_time")
    private LocalDateTime updateTime;

}
