package cn.acheng1314.device.vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class DevicePushMsgVO {

    private Long id;

    private String imgUrl;

    private String title;

    private String text;

    //是否读取 0:未读 1：已读
    private Integer status;

    private LocalDateTime createTime;

}
