package cn.acheng1314.wangyou.model;

import java.io.Serializable;

public class WYMobileAuth implements Serializable {

//    private WYMobileAuthDevice device;
    private String device;


    /**
     * "device": "{\"appPackage\":\"com.example.wangyoutest\",\"appName\":\"WangYouTest\",\"appVer\":\"1.0\",\"android\":29,\"width\":1080,\"sn\":\"\",\"android_id\":\"b313af9483d7701f\",\"height\":2265}",
     *
     *  appid : xo7yc6x
     * sign : %2BqMsNNrTr41A5MRs4MmKecrpikg%3D
     * location : Location[network 23******,114****** hAcc=30 et=+3d23h8m38s920ms vAcc=??? sAcc=??? bAcc=??? {Bundle[mParcelledData.dataSize=32]}]
     * did : 354689069793703
     * ts : 1597149947954
     */

    private String appid;
    private String sign;
    private String location;
    private String did = "354689069793703";
    /**
     * 时间戳
     */
    private String ts;

    public String getAppid() {
        return appid;
    }

    public void setAppid(String appid) {
        this.appid = appid;
    }

    public String getSign() {
        return sign;
    }

    public void setSign(String sign) {
        this.sign = sign;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getDid() {
        return did;
    }

    public void setDid(String did) {
        this.did = did;
    }

    public String getTs() {
        return ts;
    }

    public void setTs(String ts) {
        this.ts = ts;
    }
}
