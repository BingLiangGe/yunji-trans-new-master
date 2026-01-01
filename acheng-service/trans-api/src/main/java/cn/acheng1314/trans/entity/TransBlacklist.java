package cn.acheng1314.trans.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * @author fangjiawen
 * @date 2020/4/13 18:34
 * @Description: 黑名单
 */
@EqualsAndHashCode(callSuper = true)
@TableName("t_trans_blacklist")
@Data
public class TransBlacklist extends Model<TransBlacklist> {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * IP地址
     */
    @TableField(value = "ip")
    private String ip;

    /**
     * 是否锁住
     */
    @TableField(value = "isLock")
    private Boolean isLock;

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
