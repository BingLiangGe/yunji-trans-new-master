package cn.acheng1314.region.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 渠道信息
 */
@EqualsAndHashCode(callSuper = true)
@Data
@TableName("t_region")
public class Region extends Model<Region> {

    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 渠道标记，雪花id
     */
    @TableField(value = "code")
    private String code;

    /**
     * 渠道名称
     */
    @TableField(value = "name")
    private String name;

    /**
     * 对应服务商ID
     */
    @TableField(value = "service_provider_id")
    private Integer serviceProviderId;

    /**
     * 渠道描述
     */
    @TableField(value = "remark")
    private String remark;

    /**
     * 是否属于公司
     */
    @TableField(value = "is_company")
    private Boolean isCompany;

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

    /**
     * 渠道绑定的翻译通道列表
     */
    @TableField(value = "channels")
    private String channels;

    /**
     * 乐聊能否添加所有人
     */
    @TableField(value = "can_add_all")
    private Boolean canAddAll;

}
