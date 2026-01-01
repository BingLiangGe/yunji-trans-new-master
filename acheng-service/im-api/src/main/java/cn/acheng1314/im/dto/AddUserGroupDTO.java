package cn.acheng1314.im.dto;

import lombok.Data;

import java.io.Serializable;

@Data
public class AddUserGroupDTO implements Serializable {
    private String userId;       //自己的id
    private String groupCode;      //群聊id
}
