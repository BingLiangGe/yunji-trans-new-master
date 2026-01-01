package com.yunji.vo;

import com.yunji.model.ImReg;

import lombok.Data;

@Data
public class InfoVo {

    String nick;
    String headImg;
    String memberId;
    String token;
    String country;
    String countryCode;
    Integer acountType;
    String userMobile;
    Integer locked;
    Integer binding;
    Integer status;
    ImReg imReg;
}
