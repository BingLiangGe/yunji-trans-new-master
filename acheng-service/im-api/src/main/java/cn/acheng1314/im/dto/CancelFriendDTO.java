package cn.acheng1314.im.dto;

import lombok.Data;

import java.io.Serializable;

@Data
public class CancelFriendDTO implements Serializable {
    private String userId;      //自己的id
    private String friendId;    //好友id
    private Boolean type;       //false 拉黑 true 删除好友
}
