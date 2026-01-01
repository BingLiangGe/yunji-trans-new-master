package cn.acheng1314.im.dto;

import lombok.Data;

import java.io.Serializable;

@Data
public class UserGroupDTO implements Serializable {
    private String userId;      //自己的id
    private String groupCode;   //搜索的群code
}
