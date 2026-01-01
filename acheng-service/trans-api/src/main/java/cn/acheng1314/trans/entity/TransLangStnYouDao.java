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
 * @Title:
 * @Author: X-TAN
 * @Date: 2020/5/22 17:55
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName(value = "t_trans_lang_stn_youdao")
public class TransLangStnYouDao extends Model<TransLangStnYouDao> {

    /**
     * 语种id
     */
    @TableId(type = IdType.INPUT, value = "lang_id")
    private Integer langId;

    /**
     * 语言描述
     */
    @TableField(value = "lang_name_zh")
    private String langNameZh;

    /**
     * 语言code
     */
    @TableField(value = "lang_code")
    private String langCode;

    /**
     * 创建时间
     */
    @TableField(value = "create_time")
    private LocalDateTime createTime;

    /**
     * 修改时间
     */
    @TableField(value = "update_time")
    private LocalDateTime updateTime;

}
