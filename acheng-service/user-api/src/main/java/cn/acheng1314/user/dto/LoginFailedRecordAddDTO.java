package cn.acheng1314.user.dto;

import lombok.Data;

@Data
public class LoginFailedRecordAddDTO {

    private Integer id;

    private String mobile;

    //0-登录问题 1-获取验证码问题 2-账号其他问题 3-设备问题 4-翻译问题 5-充值问题 6-拾音不准确 7-等待时间长 8-翻译不准确 9-发音问题 10-操作问题 11-语种缺失
    private Integer type;

    //问题描述
    private String text;

    //网络状态
    private String networkStatus;

    private String ip;

    private int status; //状态 0-未处理 1-已处理

    private String processingResults; //处理描述

    private String username;    //用户姓名

    private String deviceTag;   //设备唯一标识

    private String feedbackUrl; //图片路径


}
