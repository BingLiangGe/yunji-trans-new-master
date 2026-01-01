package com.yunji.dto;

import lombok.Data;

@Data
public class UserInfoDto {
    private String token;
    private String phone;
    private String code;
    private String password;
    private String nick;
    private String name;

    private String headImage;

}
