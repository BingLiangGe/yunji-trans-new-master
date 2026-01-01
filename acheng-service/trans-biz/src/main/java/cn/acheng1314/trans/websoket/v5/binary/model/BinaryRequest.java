package cn.acheng1314.trans.websoket.v5.binary.model;

import cn.acheng1314.trans.enums.ActionEnum;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;

@Getter
@Setter
public class BinaryRequest implements Serializable {

    private String seq;

    private ActionEnum action;

    /**
     * 音频格式
     */
    private String format;

    public static BinaryRequest builder(String seq, String format, ActionEnum action) {
        BinaryRequest request = new BinaryRequest();
        request.setAction(action);
        request.setFormat(format);
        request.setSeq(seq);
        return request;
    }
}
