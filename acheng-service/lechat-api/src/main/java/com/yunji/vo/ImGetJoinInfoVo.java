package com.yunji.vo;

import java.util.List;

import lombok.Data;

@Data
public class ImGetJoinInfoVo {

    int code;
    int count;
    List<Infos> infos;

    @Data
    public class Infos {
        String owner;
        String tname;
        int maxusers;
        long tid;
        int size;
        String custom;


    }


}
