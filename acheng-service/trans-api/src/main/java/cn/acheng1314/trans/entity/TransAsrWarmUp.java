package cn.acheng1314.trans.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * @Title:
 * @Author: X-TAN
 * @Date: 2020/5/15 14:36
 */

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_trans_asr_warmup")
public class TransAsrWarmUp extends Model<TransAsrWarmUp> {

    /**
     * 语种id
     */
    @TableId(value = "lang_id")
    private Integer langId;

    /**
     * 语种名称
     */
    @TableField("lang_name")
    private String langName;

    /**
     * 内容描述
     */
    @TableField("data_describe")
    private String dataDescribe;

    /**
     * 音频内容
     */
    @TableField("data")
    private String data;

    /**
     * 添加时间
     */
    @TableField("create_time")
    private LocalDateTime createTime;

}
