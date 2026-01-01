package com.yunji.vo;

import java.util.List;

import lombok.Data;

@Data
public class TinfoVo {
    String icon;
    String announcement;
    long updatetime;
    int muteType;
    int uptinfomode;
    int maxusers;
    List<String> admins;
    String intro;
    long createtime;
    int upcustommode;
    String tname;
    int beinvitemode;
    int joinmode;
    long tid;
    OwnerVo owner;
    List<Members> members;

    @Data
    public class Members {
        long createtime;
        long updatetime;
        String nick;
        String accid;
        boolean mute;
        String custom;
    }

    int invitemode;
    boolean mute;
}
