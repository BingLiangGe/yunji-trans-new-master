package com.yunji.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserInfoVo {

    String nick;
    String headImg;
    String memberId;
    String country;
    String countryCode;
    String userMobile;
    private Integer joinStatus;//1未添加2已邀请3已同意

}
