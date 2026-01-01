package cn.acheng1314.trans.ats.model;

import cn.acheng1314.trans.enums.ResponseStatusEnum;
import cn.acheng1314.trans.enums.TranslationModeEnum;
import com.alibaba.fastjson.JSON;
import lombok.Data;

import java.io.Serializable;

@Data
public class AtsResponse implements Serializable {

    /**
     * 返回码
     */
    private int code = 200;

    /**
     * 消息
     */
    private String msg;

    /**
     * 语言id
     */
    private Integer from;

    /**
     * 语言id
     */
    private Integer to;

    /**
     * 请求的唯一标识
     */
    private String seq;

    /**
     * 请求的接口类型
     */
    private String action;

    /**
     * ASR or TT
     */
    private String step = TranslationModeEnum.ASR.name();

    /**
     * 返回的数据
     */
    private volatile String data;

    /**
     * 是否动态修正最终结果 true-是最终结果，false-非最终结果
     */
    private Boolean isLast;

    public AtsResponse connectionRefund() {
        AtsResponse response = new AtsResponse();
        response.step = null;
        response.code = 1002;
        response.msg = "服务连接断开";
        return this;
    }

    public AtsResponse connected() {
        AtsResponse response = new AtsResponse();
        response.step = null;
        response.code = 1000;
        response.msg = "服务连接成功";
        return this;
    }


    public AtsResponse success(Boolean isLast, String data) {
        this.data = data;
        this.isLast = isLast;
        this.code = 200;
        this.msg = null;
        return this;
    }

    public AtsResponse fail(int code, String msg) {
        this.data = null;
        this.code = code;
        this.msg = msg;
        return this;
    }

    public AtsResponse fail(ResponseStatusEnum failEnum){
        this.data = null;
        this.code = failEnum.getCode();
        this.msg = failEnum.getMessage();
        return this;
    }

    public String toJSONString() {
        return JSON.toJSONString(this);
    }

    public AtsResponse newBuilder() {
        AtsResponse atsResponse = new AtsResponse();
        atsResponse.setTo(this.to);
        atsResponse.setFrom(this.from);
        atsResponse.setData(this.data);
        atsResponse.setIsLast(this.isLast);
        atsResponse.setAction(this.action);
        atsResponse.setSeq(this.seq);
        return atsResponse;
    }

}
