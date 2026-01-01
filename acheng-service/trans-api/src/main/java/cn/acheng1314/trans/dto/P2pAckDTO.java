package cn.acheng1314.trans.dto;

import lombok.Data;

@Data
public class P2pAckDTO {

    private String action;

    private String data;

    private String receiver;

    private Integer code;

    private String method;

    private String isTS;
}
