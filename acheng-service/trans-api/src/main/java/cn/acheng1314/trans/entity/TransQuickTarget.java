package cn.acheng1314.trans.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * @author snh
 * @description: TODO
 * @date 2022/4/15
 */
@Data
@TableName(value = "t_trans_quick_target")
public class TransQuickTarget extends Model<TransQuickTarget> implements Serializable {

    @TableId(value = "id")
    private Integer id;

    @TableField(value = "quick_code")
    private String quickCode;

    @TableField(value = "lang_id")
    private Integer langId;

    @TableField(value = "target_language")
    private String targetLanguage;

    @TableField(value = "target_tts")
    private String targetTts;

    @TableField(value = "create_time")
    private LocalDateTime createTime;

    @TableField(value = "create_user")
    private String createUser;

    @TableField(value = "update_time")
    private LocalDateTime updateTime;

    @TableField(value = "update_user")
    private String updateUser;

}
