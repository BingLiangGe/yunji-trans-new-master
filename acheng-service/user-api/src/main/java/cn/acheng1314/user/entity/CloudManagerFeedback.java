package cn.acheng1314.user.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("t_cloud_manager_feedback")
public class CloudManagerFeedback extends Model<CloudManagerFeedback> {

    @TableId(type = IdType.AUTO)
    private Integer id;

    //0-登录问题 1-获取验证码问题 2-账号其他问题 3-设备问题 4-翻译问题 5-充值问题 6-拾音不准确 7-等待时间长 8-翻译不准确 9-发音问题 10-操作问题 11-语种缺失
    @TableField("type")
    private Integer type;

    @TableField("mobile")
    private String mobile;

    @TableField("text")
    private String text;

    @TableField("ip")
    private String ip;

    @TableField("network_status")
    private String networkStatus;

    @TableField("create_time")
    private LocalDateTime createTime;

    @TableField("update_time")
    private LocalDateTime updateTime;

    @TableField("status")
    private int status;

    @TableField("processing_results")
    private String processingResults;

    @TableField("username")
    private String username;

    @TableField("device_tag")
    private String deviceTag;

    @TableField("feedback_url")
    private String feedbackUrl;


}
