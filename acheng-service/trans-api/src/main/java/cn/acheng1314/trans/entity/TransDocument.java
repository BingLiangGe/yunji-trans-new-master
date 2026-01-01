package cn.acheng1314.trans.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import lombok.Data;

import java.time.LocalDateTime;

@TableName("t_trans_document")
@Data
public class TransDocument extends Model<TransDocument> {

    @TableId(type = IdType.INPUT)
    private String id;

    //任务单号
    @TableField("order_no")
    private String orderNo;

    //设备号
    @TableField("device_tag")
    private String deviceTag;

    //渠道id
    @TableField("region_id")
    private Integer regionId;

    //文件名
    @TableField("file_name")
    private String fileName;

    //文件类型 doc,docx,pdf, xlsx
    @TableField("file_type")
    private String fileType;

    //源文件id
    @TableField("source_file_id")
    private String sourceFileId;

    //源语言id
    @TableField("source_lang_id")
    private Integer sourceLangId;

    //目标文件id
    @TableField("target_file_id")
    private String targetFileId;

    //目标语言id
    @TableField("target_lang_id")
    private Integer targetLangId;

    //翻译通道
    @TableField("channel")
    private String channel;

    //翻译状态 success：成功 fail：失败 doing：翻译中
    @TableField("status")
    private String status;

    //是否删除 0：false 1：true
    @TableField("is_del")
    private int isDel;

    //描述
    @TableField("message")
    private String message;

    //扩展字段
    @TableField("ext")
    private String ext;

    @TableField("create_time")
    private LocalDateTime createTime;

    @TableField("update_time")
    private LocalDateTime updateTime;
}
