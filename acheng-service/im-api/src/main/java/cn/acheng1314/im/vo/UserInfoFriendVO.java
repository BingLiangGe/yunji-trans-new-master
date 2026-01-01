package cn.acheng1314.im.vo;

import lombok.Builder;
import lombok.Data;

import java.io.Serializable;

@Data
@Builder
public class UserInfoFriendVO implements Serializable {

    private String userId;          //id
    private String userAccount;     //账号
    private String userName;        //真实姓名
    private String headPicUrl;      //头像地址
    private String nickName;        //网名
    private Boolean isOnline;    //在线状态
    private String signature;       //签名
    private Integer gender;         //性别 1-男，2-女'
    private Boolean isFriend = false;       //是否是好友
    private Integer status;             //(-1)-删除(0)-拉黑 (1)-正常

}
