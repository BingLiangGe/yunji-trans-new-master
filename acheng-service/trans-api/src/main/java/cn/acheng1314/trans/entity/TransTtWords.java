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
 * @Title: TT翻译词典
 * @Author: X-TAN
 * @Date: 2020/6/12 20:14
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_trans_tt_words")
public class TransTtWords extends Model<TransTtWords> {

    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 源文本
     */
    @TableField(value = "from_text")
    private String fromText;

    /**
     * 目标文本
     */
    @TableField(value = "to_text")
    private String toText;

    /**
     * 源语言id
     */
    @TableField(value = "from_id")
    private Integer fromId;

    /**
     * 目标语言id
     */
    @TableField(value = "to_id")
    private Integer toId;

    /**
     * 创建时间
     */
    @TableField(value = "create_time")
    private LocalDateTime createTime;
}
