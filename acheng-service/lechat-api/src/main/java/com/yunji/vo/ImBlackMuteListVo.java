package com.yunji.vo;

import java.util.List;

import lombok.Data;

@Data
public class ImBlackMuteListVo {
    Integer code;

    List<String> mutelist;

    List<String> blacklist;

}
