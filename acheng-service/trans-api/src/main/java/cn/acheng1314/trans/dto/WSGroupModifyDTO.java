package cn.acheng1314.trans.dto;

import cn.acheng1314.trans.entity.WebSocketGroup;
import lombok.Data;

@Data
public class WSGroupModifyDTO {

    private Long id;

    private String group;

    private String desc;

    public WebSocketGroup getWSGroup(){
        WebSocketGroup webSocketGroup = new WebSocketGroup();
        webSocketGroup.setGroupCode(group);
        webSocketGroup.setDescription(desc);
        webSocketGroup.setId(id);
        return webSocketGroup;
    }
}
