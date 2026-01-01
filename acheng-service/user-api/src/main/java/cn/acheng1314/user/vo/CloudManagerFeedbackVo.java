package cn.acheng1314.user.vo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class CloudManagerFeedbackVo {
    private Integer id;

    //反馈类型 0-登录问题 1-获取验证码问题 2-账号其他问题 3-设备问题 4-翻译问题 5-充值问题
    private Integer type;

    //手机号
    private String mobile;

    //问题描述
    private String text;

    //ip地址
    private String ip;

    //网络状态
    private String networkStatus;

    //创建时间
    private LocalDateTime createTime;

    //更新时间
    private LocalDateTime updateTime;

    //处理状态 0-未处理 1-已处理
    private int status;

    //处理描述
    private String processingResults;

    //用户名
    private String username;

    //设备号
    private String deviceTag;

    //设备类型名称
    private String deviceTypeName;

}
