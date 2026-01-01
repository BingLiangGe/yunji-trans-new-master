package cn.acheng1314.trans.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import org.apache.ibatis.type.JdbcType;

import java.time.LocalDateTime;

@Data
@TableName("t_trans_common_result")
public class TransCommonResult {

    @TableId(type = IdType.INPUT)
    private String id;

    @TableField("trans_content")
    private String transContent;

    @TableField("from_id")
    private Integer fromId;

    @TableField("to_id")
    private Integer toId;

    @TableField("result_txt")
    private String resultTxt;

    @TableField("result_url")
    private String resultUrl;

    @TableField("audio_format")
    private String audioFormat;

    @TableField("audio_rate")
    private Integer audioRate;

    @TableField(value = "creat_time", jdbcType = JdbcType.TIMESTAMP)
    private LocalDateTime crestTime;

    @TableField(value = "update_time", jdbcType = JdbcType.TIMESTAMP)
    private LocalDateTime updateTime;
}
