package cn.acheng1314.user.dto;

import lombok.Data;

import javax.validation.constraints.NotNull;

@Data
public class CloudManagerUserInfoModifyDTO {

    private String headImgUrl;

    private String userName;

    private String userAccount;

    private String newUserAccount;

}
