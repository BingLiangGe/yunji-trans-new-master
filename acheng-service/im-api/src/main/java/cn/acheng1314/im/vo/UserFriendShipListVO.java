package cn.acheng1314.im.vo;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
public class UserFriendShipListVO implements Serializable {
    private String userId;          //用户id
    private String headPicUrl;      //头像地址
    private String nickName;        //好友备注
    private LocalDateTime lastOnlineTime;        //最后在线时间

}
