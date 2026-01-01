package net.labymod.opus;

import java.io.Serializable;
import java.util.List;

public class ResponseWrap implements Serializable {
    private Integer code = 200;
    private String msg = "OK";

    private List<byte[]> data;

    public Integer getCode() {
        return code;
    }

    public void setCode(Integer code) {
        this.code = code;
    }

    public String getMsg() {
        return msg;
    }

    public void setMsg(String msg) {
        this.msg = msg;
    }

    public List<byte[]> getData() {
        return data;
    }

    public void setData(List<byte[]> data) {
        this.data = data;
    }
}
