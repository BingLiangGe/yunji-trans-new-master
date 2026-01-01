package cn.acheng1314.im.dto;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

@Data
public class AddGroupDTO implements Serializable {
    private String userId;          //创建者用户id
    private String groupName;       //群名称
    private String headPicUrl;      //群头像地址
    private String signature;     //群简介
    private List<String> userIds; //选择的群员id列表
}
