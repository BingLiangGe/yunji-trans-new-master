package cn.acheng1314.trans.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * @Title: 异步转写子翻译任务
 * @Author: X-TAN
 * @Date: 2020/6/20 14:32
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_trans_async_sub_task")
public class TransAsyncSubTask extends Model<TransAsyncSubTask> {

    @TableId(value = "id", type = IdType.INPUT)
    private String id;

    /**
     * 转写任务编号
     */
    @TableField(value = "task_no")
    private String taskNo;

    /**
     * 云文件id
     */
    @TableField(value = "file_id")
    private String fileId;

    @TableField(value = "cloud_folder_id")
    private String cloudFolderId;

    /**
     * 区域id
     */
    @TableField(value = "region_id")
    private Integer regionId;

    /**
     * 翻译通道id
     */
    @TableField(value = "channel_id")
    private Integer channelId;

    /**
     * 设备编号
     */
    @TableField(value = "device_tag")
    private String deviceTag;


    /**
     * 转写状态：FAIL-翻译失败，DOING-翻译中，SUCCESS-翻译完成
     */
    @TableField(value = "status")
    private String status;

    /**
     * 翻译失败的状态描述
     */
    @TableField(value = "msg")
    private String msg;

    /**
     * 是否已经删除掉了文件 0-false 1-true
     */
    @TableField(value = "is_del")
    private Boolean isDel;

    /**
     * 源语言id
     */
    @TableField(value = "source_lang_id")
    private Integer sourceLangId;

    /**
     * 是否为转写得到的源文本 0-false 1-true
     */
    @TableField(value = "is_transfer_txt")
    private Boolean isTransferTxt;

    @TableField(value = "create_time")
    private LocalDateTime createTime;

    @TableField(value = "update_time")
    private LocalDateTime updateTime;
}
