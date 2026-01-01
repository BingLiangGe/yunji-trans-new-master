package acheng1314.cn.util;

import acheng1314.cn.util.okhttp.HttpMethod;
import acheng1314.cn.util.okhttp.OkUtil;
import lombok.extern.slf4j.Slf4j;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.HashMap;
import java.util.Map;

/**
 * ip地址区域工具
 */
@Slf4j
public final class IPAddressUtils {
    private static final String baiduHost = "https://sp0.baidu.com/8aQDcjqpAAV3otqbppnN2DJv/api.php";
    private static final String tobaoHost = "http://ip.taobao.com/service/getIpInfo.php";

    /**
     * 淘宝获取ip区域
     *
     * @param ip
     * @return
     */
    public static String taobaoGetIPInfo(String ip) {
        InputStream inputStream = OkUtil.instance(tobaoHost)
                .method(HttpMethod.GET)
                .params("ip", ip)
                .executeStream();
        try {
            BufferedReader reader = new BufferedReader(new InputStreamReader(
                    inputStream, "gbk"));// 往对端写完数据对端服务器返回数据
            // ,以BufferedReader流来读取
            StringBuffer buffer = new StringBuffer();
            String line = "";
            while ((line = reader.readLine()) != null) {
                buffer.append(line);
            }
            System.out.println(buffer.toString());
            reader.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }


    /**
     * 百度获取ip参数
     *
     * @param ip
     * @return
     */
    public static Map<String, Object> buildBaiduMap(String ip) {
        Map<String, Object> params = new HashMap<>();
        params.put("query", ip);
        params.put("co", "");
        params.put("resource_id", "6006");
        params.put("ie", "utf8");
        params.put("oe", "gbk");
        params.put("format", "json");
        params.put("tn", "baidu");
        return params;
    }

    /**
     * 百度获取ip地区信息
     *
     * @param ip
     * @return
     */
    public static String baiduGetIPInfo(String ip) {

        InputStream inputStream = OkUtil.instance(baiduHost)
                .method(HttpMethod.GET)
                .params(buildBaiduMap(ip))
                .executeStream();
        try {
            BufferedReader reader = new BufferedReader(new InputStreamReader(
                    inputStream, "gbk"));// 往对端写完数据对端服务器返回数据
            // ,以BufferedReader流来读取
            StringBuffer buffer = new StringBuffer();
            String line = "";
            while ((line = reader.readLine()) != null) {
                buffer.append(line);
            }
            reader.close();
            return buffer.toString();
        } catch (Exception e) {
            log.info("百度获取ip信息异常--->{}", e);
            return null;
        }

    }


    private StringBuffer buffer;

    public static void main(String[] args) {

        String str = baiduGetIPInfo("116.30.195.171");
        //  http://ip.taobao.com/service/getIpInfo.php?ip=116.30.195.171
        http:
//ip.qq.com/cgi-bin/searchip?searchip1=116.30.195.171
        System.out.println(str);

        if (args.length != 2) {
            System.out.println("Usage: java FileChanger inputFile outputFile");
            System.exit(1);
        }


    }

}
