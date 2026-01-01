package cn.acheng1314.trans.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import lombok.Data;

import java.io.Serializable;

/**
 * @author snh
 * @description: TODO
 * @date 2022/4/15
 */
@Data
@TableName(value = "t_trans_quick_config")
public class TransQuickConfig extends Model<TransQuickConfig> implements Serializable {

    @TableId(value = "lang_id")
    private Integer langId;

    @TableId(value = "name")
    private String name;

}
