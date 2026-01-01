package com.yunji.vo;

import java.util.List;

import lombok.Data;

@Data
public class GroupInfoVo {
    String icon;
    String announcement;
    long updatetime;
    int muteType;
    int uptinfomode;
    int maxusers;
    String intro;
    int size;
    long createtime;
    String upcustommode;
    String owner;
    String tname;
    int beinvitemode;
    int joinmode;
    long tid;
    List<String> members;
    int invitemode;
    boolean mute;
}
