package cn.acheng1314.region.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * @author fangjiawen
 * @date 2020/4/11 14:06
 * @Description: 国家代码配置表
 */
@EqualsAndHashCode(callSuper = true)
@Data
@TableName(value = "t_country_code_config")
public class CountryCodeConfig extends Model<CountryCodeConfig> {


    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 英文简称
     */
    @TableField(value = "short_name")
    private String shortName;

    /**
     * 中文名称
     */
    @TableField(value = "chinese_name")
    private String chineseName;

    /**
     * 英文全称
     */
    @TableField(value = "full_name")
    private String fullName;

    /**
     * 创建时间
     */
    @TableField(value = "create_time")
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    @TableField(value = "update_time")
    private LocalDateTime updateTime;


}
