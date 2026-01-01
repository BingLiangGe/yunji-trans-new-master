package cn.acheng1314.trans.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import lombok.*;

import java.time.LocalDateTime;

/**
 * 翻译服务通道
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName(value = "t_trans_channel")
@Builder(toBuilder = true)
@AllArgsConstructor
@NoArgsConstructor
public class TransChannel extends Model<TransChannel> {
    /**
     * 主键
     */
    @TableId(type = IdType.AUTO)
    private Integer id;


    /**
     * 通道名称
     */
    @TableField(value = "channel_name")
    private String channelName;

    /**
     * 通道code
     */
    @TableField(value = "channel_code")
    private String channelCode;

    /**
     * 通道tts请求返回的音频格式
     */
    @TableField(value = "tts_audio_format")
    private String ttsAudioFormat;

    /**
     * 通道支持异步转写的音频格式
     */
    @TableField(value = "aasr_audio_format")
    private String aasrAudioFormat;

    /**
     * 异步转写支持文件流上传还是，文件地址上传
     * byte 或者 url
     */
    @TableField(value = "aasr_byte_or_url")
    private String aasrByteOrUrl;


    /**
     * 通道tts请求返回的音频采样率
     */
    @TableField(value = "tts_audio_rate")
    private Integer ttsAudioRate;

    /**
     * asr服务预热到期时间（分钟）
     */
    @TableField(value = "asr_preheat_time")
    private Integer asrPreheatTime;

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