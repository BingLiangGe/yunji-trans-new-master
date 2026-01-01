package cn.acheng1314.im.dto;

import lombok.Data;

import java.io.Serializable;

/**
 * 用户
 */
@Data
public class UserInfoDTO implements Serializable {

    /**
     * 用户id
     */
    private String id;

    /**
     * 真实姓名
     */
    private String name;

    /**
     * 账号
     */
    private String account;

    /**
     * 密码
     */
    private String password;

    /**
     * 性别
     */
    private Integer gender;

    /**
     * 绑定手机号
     */
    private String phone;

    /**
     * 绑定邮箱
     */
    private String email;

    /**
     * 用户昵称（网名）
     */
    private String nickName;

    /**
     * 头像地址
     */
    private String headPicUrl;

    /**
     * 签名
     */
    private String signature;

}
