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
 * 翻译修正记录表
 */
@EqualsAndHashCode(callSuper = true)
@TableName("t_trans_correction_record")
@Data
public class TransCorrectionRecord extends Model<TransCorrectionRecord> {

    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 翻译记录id
     */
    @TableField(value = "log_id")
    private String logId;

    /**
     * 翻译类型 ASR | TT | TTS
     */
    @TableField(value = "type")
    private String type;

    /**
     * 状态：已处理，未处理
     */
    @TableField(value = "status")
    private Boolean status;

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
