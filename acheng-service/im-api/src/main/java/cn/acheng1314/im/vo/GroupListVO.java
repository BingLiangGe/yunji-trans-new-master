package cn.acheng1314.im.vo;

import lombok.Data;

import java.io.Serializable;

@Data
public class GroupListVO implements Serializable {

    private String groupId;          //用户id
    private String headPicUrl;      //头像地址
    private String groupName;        //群名称
    private Integer status;          //-1屏蔽，0-接收消息但不提醒，1-正常接收消息
    private Boolean power;          //0-普通成员，1-群主
    private int number;             //数量
}
