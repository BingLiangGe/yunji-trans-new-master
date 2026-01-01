package cn.acheng1314.trans.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import org.apache.ibatis.type.JdbcType;

import java.time.LocalDateTime;

@Data
@TableName("t_trans_common_answer")
public class TransCommonAnswer {

    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    @TableField(value = "question")
    private String question;

    @TableField(value = "answer")
    private String answer;

    @TableField(value = "region_id")
    private Integer regionId;

    //添加时间
    @TableField(value = "creat_time", jdbcType = JdbcType.TIMESTAMP)
    private LocalDateTime creatTime;

    //更新时间
    @TableField(value = "update_time", jdbcType = JdbcType.TIMESTAMP)
    private LocalDateTime updateTime;
}
