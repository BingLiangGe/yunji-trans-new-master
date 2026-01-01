package cn.acheng1314.trans.dto;

import lombok.Data;

@Data
public class WebSocketTopicAddDTO {

    private String topic;

    private String desc;

    private Long groupId;
}
