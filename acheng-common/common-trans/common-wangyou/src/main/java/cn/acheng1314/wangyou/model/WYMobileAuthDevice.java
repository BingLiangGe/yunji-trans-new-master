package cn.acheng1314.wangyou.model;

import lombok.Data;

import java.io.Serializable;

@Data
public class WYMobileAuthDevice implements Serializable {


    /**
     * imei : 862561039852478
     * appPackage : com.example.wangyoutest
     * android : 25
     * width : 1080
     * height : 1920
     * sn : f20be515
     * appVer : 1.0
     * appName : WangYouTest
     * android_id : 4c79bb59aa5e1b8e
     */

    private String imei;
    private String appPackage;
    /**
     * 安卓设备的版本：安卓10：29
     *
     * @see cn.acheng1314.wangyou.enums.AndroidVersionEnum
     */
    private int android = 29;
    private int width = 1080;
    private int height = 1920;
    private String sn;
    private String appVer;
    private String appName;
    private String android_id;

    public String getImei() {
        return imei;
    }

    public void setImei(String imei) {
        this.imei = imei;
    }
}
