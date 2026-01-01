package cn.acheng1314.trans.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import org.apache.ibatis.type.JdbcType;

import java.time.LocalDateTime;
import java.util.Date;

@TableName("t_trans_common_region")
@Data
public class TransCommonRegion {

    @TableId(value = "id", type = IdType.AUTO)
    private String id;

    //渠道ID
    @TableField("region_id")
    private Long regionId;

    //渠道名称
    @TableField("region_name")
    private String regionName;

    //翻译文本
    @TableField("trans_content")
    private String transContent;

    //原语言ID
    @TableField("from_id")
    private String fromId;

    //原语言名称
    @TableField("from_name")
    private String fromName;

    //使用类型 0:快捷用语  1:常用问答
    @TableField("use_type")
    private Integer useType;

    //添加时间
    @TableField(value = "creat_time", jdbcType = JdbcType.TIMESTAMP)
    private LocalDateTime creatTime;

    //更新时间
    @TableField(value = "update_time", jdbcType = JdbcType.TIMESTAMP)
    private LocalDateTime updateTime;
}
