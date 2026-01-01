package com.yunji.ws.dto;

import lombok.Data;

import java.io.Serializable;

@Data
public class StringMsgDTO implements Serializable {

    /**
     * 传输内容，tts的时候 这里是HEX字符串
     */
    private String data;

    private Long fromId;

    private Long toId;

}
