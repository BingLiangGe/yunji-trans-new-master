package cn.acheng1314.trans.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
@TableName("t_trans_lang_dog")
public class TransLangDog extends Model<TransLangDog> {

    @TableId(type = IdType.AUTO)
    private Integer id;

    @TableField("lang_name_zh")
    private String langNameZh;

    @TableField("lang_name_en")
    private String langNameEn;

    @TableField("lang_id")
    private Integer langId;

    @TableField("create_time")
    private String createTime;

    @TableField("update_time")
    private String updateTime;
}
