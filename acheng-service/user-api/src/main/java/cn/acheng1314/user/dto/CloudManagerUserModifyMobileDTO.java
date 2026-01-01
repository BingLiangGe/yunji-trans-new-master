package cn.acheng1314.user.dto;

import lombok.Data;

@Data
public class CloudManagerUserModifyMobileDTO {

    private String oldMobile;

    private String newMobile;

    private String countryCode;
}
