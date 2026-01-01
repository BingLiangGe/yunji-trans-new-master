package com.yunji.dto;

import javax.validation.constraints.NotBlank;

import lombok.Data;

@Data
public class FriendApplyCountDto {
    @NotBlank(message = "账号不能为空")
    private String accid;
}
