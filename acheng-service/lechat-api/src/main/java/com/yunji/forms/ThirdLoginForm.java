package com.yunji.forms;

import lombok.Data;

@Data
public class ThirdLoginForm {
    private Integer type;
    private String openId;
    private String token;
    private Integer sex;
    private String userIcon;
    private String userName;
    private String unionid;
    private Integer superiorId;

}
