package cn.acheng1314.im.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 企业信息表
 */
@EqualsAndHashCode(callSuper = true)
@Data
@TableName("t_im_enterprise_info")
public class EnterpriseInfo extends Model<EnterpriseInfo> implements Serializable {

    /**
     * 企业id
     */
    @TableId(value = "id", type = IdType.INPUT)
    private String id;

    /**
     * 企业名称
     */
    @TableField(value = "name")
    private String name;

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
