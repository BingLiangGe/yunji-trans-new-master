package cn.acheng1314.netty.pojo;

import lombok.Data;

@Data
public class ReqParam implements java.io.Serializable {


    public String deviceId;
    public Integer deviceType;
    public String token;
    public String sign;
    public Long time;
    public Integer lang;
}
