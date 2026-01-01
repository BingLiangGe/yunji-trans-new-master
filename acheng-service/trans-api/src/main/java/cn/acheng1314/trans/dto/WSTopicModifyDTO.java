package cn.acheng1314.trans.dto;

import cn.acheng1314.trans.entity.WebSocketGroup;
import cn.acheng1314.trans.entity.WebSocketTopic;
import lombok.Data;

@Data
public class WSTopicModifyDTO {

    private Long id;

    private String topic;

    private Long groupId;

    private String desc;

    public WebSocketTopic getWSTopic(){
        WebSocketTopic webSocketTopic = new WebSocketTopic();
        webSocketTopic.setTopic(topic);
        webSocketTopic.setGroupId(groupId);
        webSocketTopic.setDescription(desc);
        webSocketTopic.setId(id);
        return webSocketTopic;
    }
}
