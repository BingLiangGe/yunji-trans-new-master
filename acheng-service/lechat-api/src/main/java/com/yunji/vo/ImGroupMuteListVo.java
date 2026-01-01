package com.yunji.vo;

import java.util.List;

import lombok.Data;

@Data
public class ImGroupMuteListVo {

    int code;
    List<Mutes> mutes;

    @Data
    public class Mutes {
        String nick;
        String accid;
        long tid;
        int type;
    }
}
