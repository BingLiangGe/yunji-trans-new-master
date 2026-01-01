package cn.acheng1314.trans.dto;

import lombok.Data;

@Data
public class WebSocketBindingAddDTO {

    private String group;

    private String topic;

    private String serverCode;

    private String desc;
}
