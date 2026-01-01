package cn.acheng1314.trans.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * @Title: 服务源表映射
 * @Author: X-TAN
 * @Date: 2020/4/10 22:19
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName(value = "t_trans_property")
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TransProperty extends Model<TransProperty> {

    @TableId(type = IdType.AUTO)
    private Integer id;

    /**
     * 翻译通道
     */
    @TableField(value = "channel_id")
    private Integer channelId;

    /**
     * 服务名称
     */
    @TableField(value = "name")
    private String name;

    /**
     * 账号JSON数据
     */
    @TableField(value = "data")
    private String data;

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
     * 状态 true启用 false禁用
     */
    @TableField(value = "status")
    private Boolean status;

    /**
     * 过期日期
     */
    @TableField(value = "expired_time")
    private LocalDate expiredTime;
}
