package cn.acheng1314.trans.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import org.apache.ibatis.type.JdbcType;

import java.time.LocalDateTime;

/**
 * 系统常用语
 */
@Data
@TableName("t_trans_common_system")
public class TransCommonSystem {

    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField("region_id")
    private Long regionId;

    @TableField("region_name")
    private String regionName;

    @TableField("trans_content")
    private String transContent;

    @TableField("from_id")
    private Long fromId;

    @TableField("from_name")
    private String fromName;

    @TableField("use_type")
    private Integer useType;

    @TableField("device_type")
    private Integer deviceType;

    @TableField(value = "creat_time", jdbcType = JdbcType.TIMESTAMP)
    private LocalDateTime creatTime;

    @TableField(value = "update_time", jdbcType = JdbcType.TIMESTAMP)
    private LocalDateTime updateTime;
}
