package cn.acheng1314.trans.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 翻译记录表-asr
 */
@EqualsAndHashCode(callSuper = true)
@TableName("t_trans_async_task")
@Data
@Builder(toBuilder = true)
@AllArgsConstructor
@NoArgsConstructor
public class TransAsyncTask extends Model<TransAsyncTask> {

    @TableId(value = "task_no", type = IdType.INPUT)
    private String taskNo;


    @TableField(value = "file_id")
    private String fileId;

    /**
     * 翻译通道返回的任务id
     */
    @TableField(value = "device_tag")
    private String deviceTag;

    /**
     * 渠道id
     */
    @TableField(value = "region_id")
    private Integer regionId;

    /**
     * 翻译通道id
     */
    @TableField(value = "channel_id")
    private Integer channelId;

    /**
     * 转写状态：-1-转写失败，1-创建完成，2-上传中，3-转写中，4-转写完成
     */
    @TableField(value = "status")
    private Integer status;

    /**
     * 转写状态：任务状态值的描述信息
     */
    @TableField(value = "msg")
    private String msg;

    /**
     * 语言id
     */
    @TableField(value = "lang_id")
    private Integer langId;

    /**
     * 文件名称
     */
    @TableField(value = "file_name")
    private String fileName;

    /**
     * 文件大小
     */
    @TableField(value = "file_size")
    private BigDecimal fileSize;

    /**
     * 网盘类型
     */
    @TableField(value = "sky_drive_type")
    private String skyDriveType;

    /**
     * 语音时长
     */
    @TableField(value = "time")
    private BigDecimal time;

    /**
     * 是否已经删除了文件
     */
    @TableField(value = "is_del")
    private Boolean isDel;

    /**
     * 网盘目录id
     */
    @TableField(value = "cloud_folder_id")
    private String cloudFolderId;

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

