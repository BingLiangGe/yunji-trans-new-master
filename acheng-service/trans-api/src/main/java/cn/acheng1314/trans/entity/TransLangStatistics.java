package cn.acheng1314.trans.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("t_trans_lang_statistics")
public class TransLangStatistics extends Model<TransLangStatistics> {

    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField("country")
    private String country;

    @TableField("country_code")
    private String countryCode;

    @TableField("province")
    private String province;

    @TableField("province_id")
    private Long provinceId;

    @TableField("city")
    private String city;

    @TableField("city_id")
    private Long cityId;

    @TableField("from_id")
    private Long fromId;

    @TableField("to_id")
    private Long toId;

    @TableField("score")
    private Long score;

    @TableField("create_time")
    private LocalDateTime createTime;

    @TableField("update_time")
    private LocalDateTime updateTime;
}
