package cn.acheng1314.device.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class MQBindingDTO {

    //手机号
    private String phone;

    //名称
    private String userName;

    //-2 解绑成功 -1 绑定失败 1扫码中 2绑定成功
    private Integer status;

    //头像地址
    private String imgUrl;
}
