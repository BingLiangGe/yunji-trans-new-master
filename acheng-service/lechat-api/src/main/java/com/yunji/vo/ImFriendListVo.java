package com.yunji.vo;

import java.util.List;

import lombok.Data;

@Data
public class ImFriendListVo {

    Integer code;
    Integer size;
    List<Friends> friends;

    @Data
    public class Friends {
        String createtime;
        String ex;
        String serverex;
        String bidirection;
        String updatetime;
        String faccid;
    }

}
