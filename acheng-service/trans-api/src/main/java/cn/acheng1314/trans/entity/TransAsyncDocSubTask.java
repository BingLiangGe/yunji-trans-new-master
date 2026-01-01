package cn.acheng1314.trans.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_trans_async_doc_sub_task")
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TransAsyncDocSubTask extends Model<TransAsyncDocSubTask> {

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
     * 是否为转写得到的源文本 0-false 1-true
     */
    @TableField(value = "is_transfer_txt")
    private Boolean isTransferTxt;

    @TableField(value = "create_time")
    private LocalDateTime createTime;

    @TableField(value = "update_time")
    private LocalDateTime updateTime;

    /**
     * 翻译狗订单号
     */
    @TableField(value = "order_no")
    private String orderNo;

    /**
     * 文件大小
     */
    @TableField(value = "file_size")
    private BigDecimal fileSize;

    /**
     * 语言id
     */
    @TableField(value = "lang_id")
    private Integer langId;

}
