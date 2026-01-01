package cn.acheng1314.trans.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import lombok.*;

import java.time.LocalDateTime;

/**
 * @Title: 权重表映射
 * @Author: X-TAN
 * @Date: 2020/4/10 22:19
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName(value = "t_trans_weight")
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TransWeight extends Model<TransWeight> {


    @TableId(type = IdType.AUTO)
    private Integer id;
    /**
     * 翻译服务类型
     */

    @TableField(value = "trans_type")
    private String transType;

    /**
     * 对应的渠道Id
     */
    @TableField(value = "channel_id")
    private Integer channelId;

    /**
     * 权重
     */
    @TableField(value = "weight")
    private Integer weight;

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
