package cn.acheng1314.app.vo;

import lombok.Data;

import javax.validation.constraints.NotBlank;

@Data
public class AppUpdateVO {

    @NotBlank(message = "终端类型不能为空")
    private String terminalType;
}
