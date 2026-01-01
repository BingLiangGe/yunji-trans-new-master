package cn.acheng1314.trans.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import lombok.*;

import java.time.LocalDateTime;

/**
 * @Title: TT翻译通道翻译词典详细表
 * @Author: X-TAN
 * @Date: 2020/6/12 20:14
 */
@Data
@Builder(toBuilder = true)
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
@TableName("t_trans_tt_channel_words")
public class TransTtChannelWords extends Model<TransTtChannelWords> {

    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 术语id
     */
    @TableField(value = "word_id")
    private Integer wordId;

    /**
     * 翻译通道对于术语给的唯一标识
     */
    @TableField(value = "top_id")
    private String topId;

    /**
     * 源语言id
     */
    @TableField(value = "property_id")
    private Integer propertyId;

    /**
     * 目标语言id
     */
    @TableField(value = "channel_id")
    private Integer channelId;

    /**
     * 目标语言id
     */
    @TableField(value = "msg")
    private String msg;

    /**
     * 渠道入库状态
     */
    @TableField(value = "status")
    private Boolean status;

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

    /**
     * @param wordId    术语id
     * @param channelId 通道id
     * @param paramsId  参数id
     * @return
     */
    public static TransTtChannelWords channelWordsBuilder(Integer wordId, Integer channelId, Integer paramsId) {
        return TransTtChannelWords.builder()
                .wordId(wordId)
                .channelId(channelId)
                .propertyId(paramsId)
                .build();
    }

    /**
     * 新增术语返回的状态与结果封装
     *
     * @param channelWords 通道术语记录
     * @param topId        通道的术语唯一标记
     * @param status       上送通道术语状态
     * @param msg          上送通道术语信息
     * @return
     */
    public TransTtChannelWords channelWordsToBuilder(String topId, Boolean status, String msg) {
        return this.toBuilder()
                .topId(topId)
                .status(status)
                .msg(msg)
                .build();
    }

}
