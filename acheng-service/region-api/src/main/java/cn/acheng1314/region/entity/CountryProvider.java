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
 * @date 2020/4/13 09:24
 * @Description: 国家服务商关联表
 */
@EqualsAndHashCode(callSuper = true)
@Data
@TableName("t_country_provider")
public class CountryProvider extends Model<CountryProvider> {

    //一个服务商可以绑定多个国家，一个国家不能有多个服务商

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 提供商id
     */
    @TableField(value = "provider_id")
    private Integer providerId;

    /**
     * 国家id
     */
    @TableField(value = "country_id")
    private Long countryId;

    /**
     * 国家简码
     */
    @TableField(value = "country_short_name")
    private String countryShortName;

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
