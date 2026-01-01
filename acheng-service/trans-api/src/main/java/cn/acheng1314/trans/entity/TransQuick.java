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
@TableName("t_trans_quick")
public class TransQuick extends Model<TransQuick> implements Serializable {

    @TableId(value = "quick_code")
    private String quickCode;

    @TableField(value = "lang_id")
    private Integer langId;

    @TableField(value = "quick_language")
    private String quickLanguage;

    @TableField(value = "create_time")
    private LocalDateTime createTime;

    @TableField(value = "create_user")
    private String createUser;

    @TableField(value = "update_time")
    private LocalDateTime updateTime;

    @TableField(value = "update_user")
    private String updateUser;

}
