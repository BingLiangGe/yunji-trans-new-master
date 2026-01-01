package cn.acheng1314.app.vo;

import lombok.Data;

@Data
public class UserCheckCodeVO {

    private boolean status;

    private String securityCode;
}
