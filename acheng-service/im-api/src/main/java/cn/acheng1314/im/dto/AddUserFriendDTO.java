package cn.acheng1314.im.dto;

import lombok.Data;

@Data
public class AddUserFriendDTO {
    private String userId;       //自己的id
    private String friendId;     //用户id
}
