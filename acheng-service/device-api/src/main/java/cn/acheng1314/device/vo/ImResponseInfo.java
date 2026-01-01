package cn.acheng1314.device.vo;

import lombok.Data;

import java.io.Serializable;

@Data
public class ImResponseInfo implements Serializable{

    private String token;
    private String name;
    private String accid;
    private String matchCode;
    private String matchDeviceId;
    private String screenCode;
    private String screenUrl;
}
