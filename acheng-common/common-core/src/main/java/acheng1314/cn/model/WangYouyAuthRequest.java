package acheng1314.cn.model;

import acheng1314.cn.util.Assert;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;

import java.io.Serializable;

@Data
public class WangYouyAuthRequest implements Serializable {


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
    private String sn; // 设备编号
    private String imei; // 入库网优的设备编号
    private String appPackage; //app包名
    private Integer android;//安卓版本
    private Integer width;//屏幕长度
    private Integer height;//屏幕高度
    private String appVer;//app版本号
    private String appName;//app名称
    private String android_id;//安卓系统唯一标识

    /**
     * 设备认证参数检查，以及认证实体构建
     *
     * @param request 设备连接参数
     * @return
     */
    public static WangYouyAuthRequest builderByDevice(String imei, WangYouyAuthRequest request) {
        request.setImei(imei);
        request.setSn(imei);
        Assert.check(null == request.getAndroid(), "android 不能为空");
        Assert.check(null == request.getHeight(), "height 不能为空");
        Assert.check(null == request.getWidth(), "width 不能为空");
        Assert.check(StringUtils.isBlank(request.getAndroid_id()), "android_id 不能为空");
        Assert.check(StringUtils.isBlank(request.getAppName()), "appName 不能为空");
        Assert.check(StringUtils.isBlank(request.getAppPackage()), "appPackage 不能为空");
        Assert.check(StringUtils.isBlank(request.getAppVer()), "appVer 不能为空");
        return request;
    }

    /**
     * 构建随机totken请求实体
     *
     * @return
     */
    public static WangYouyAuthRequest builder(String imei, String appPackage, String appVer, String appName, String android_id, Integer width, Integer height, Integer android) {
        WangYouyAuthRequest wangYouyAuthRequest = new WangYouyAuthRequest();
        wangYouyAuthRequest.setImei(imei);
        wangYouyAuthRequest.setAppPackage(appPackage);
        wangYouyAuthRequest.setAndroid(android);
        wangYouyAuthRequest.setWidth(width);
        wangYouyAuthRequest.setHeight(height);
        wangYouyAuthRequest.setAppVer(appVer);
        wangYouyAuthRequest.setAppName(appName);
        wangYouyAuthRequest.setAndroid_id(android_id);
        return wangYouyAuthRequest;
    }

}
