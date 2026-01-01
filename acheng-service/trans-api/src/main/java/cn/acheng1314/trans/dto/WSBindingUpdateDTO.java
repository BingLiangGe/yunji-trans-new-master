package cn.acheng1314.trans.dto;


import cn.acheng1314.trans.entity.WebSocketBinding;
import lombok.Data;

@Data
public class WSBindingUpdateDTO {

    private Long id;

    private String groupCode;

    private String topic;

    private String serverCode;

    private String desc;

    public WebSocketBinding getBinding(){
        WebSocketBinding webSocketBinding = new WebSocketBinding();
        webSocketBinding.setTopic(topic);
        webSocketBinding.setServerCode(serverCode);
        webSocketBinding.setGroupCode(groupCode);
        webSocketBinding.setDescription(desc);
        return webSocketBinding;
    }
}
