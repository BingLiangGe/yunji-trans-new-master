package cn.acheng1314.trans.ats.wangyou.model;

import java.io.Serializable;

public class AuthResponse implements Serializable {

    /**
     * code : 0
     * msg : success
     * token : Exw7dxqkOZ6IyLPCzt8AZp78eWlizC5O8IKR6ozmaEwp5ETM3mQAinXZyCgpNXVujATNIy05oeEfEVueFmWSEA
     */

    private Integer code;
    private String msg;
    private String token;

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

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    @Override
    public String toString() {
        return "WYMobileResponse{" +
                "code=" + code +
                ", msg='" + msg + '\'' +
                ", token='" + token + '\'' +
                '}';
    }

}
