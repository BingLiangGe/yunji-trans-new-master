package cn.acheng1314.trans.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("t_trans_oss_file")
public class TransOssFile extends Model<TransOssFile> {

    @TableId(type = IdType.AUTO)
    private Integer id;

    @TableField("prefix")
    private String prefix;

    @TableField("suffix")
    private String suffix;

    @TableField("file_url")
    private String fileUrl;

    @TableField("create_time")
    private LocalDateTime createTime;

    @TableField("update_time")
    private LocalDateTime updateTime;
}
