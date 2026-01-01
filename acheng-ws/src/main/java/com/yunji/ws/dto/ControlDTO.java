package com.yunji.ws.dto;

import lombok.Data;

import java.io.Serializable;

/**
 * @param <T>
 */
@Data
public class ControlDTO<T extends Serializable> implements Serializable {
    /**
     * 操作类型
     */
    private String action;

    private T data;

    /**
     * 标记，在上送asr和ocr的操作的时候，会有start/doing/end类型
     */
    private String flag;

    /**
     * 时间戳和设备标记，用下划线分割
     */
    private String seq;

    /**
     * 请求类型，request为上送报文，response为下发报文
     */
    private String method;

    private String topic;

}
