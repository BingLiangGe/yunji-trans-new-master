package cn.acheng1314.im.dto;

import lombok.Data;

import java.io.Serializable;

@Data
public class UserFriendDTO implements Serializable {
    private String userId;      //自己的id
    private String userAccount; //查询用户的账号
}
