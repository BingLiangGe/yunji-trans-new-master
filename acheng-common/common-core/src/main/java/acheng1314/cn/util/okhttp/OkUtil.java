package acheng1314.cn.util.okhttp;

import acheng1314.cn.util.okhttp.model.GzipRequestInterceptor;
import acheng1314.cn.util.okhttp.model.HttpParam;
import acheng1314.cn.util.okhttp.utils.LogInterceptor;
import acheng1314.cn.util.okhttp.utils.RequestFactory;
import acheng1314.cn.util.okhttp.utils.SSLUtil;
import acheng1314.cn.util.okhttp.utils.TextUtil;
import lombok.SneakyThrows;
import okhttp3.*;
import org.springframework.util.CollectionUtils;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.Serializable;
import java.util.List;
import java.util.Map;
import java.util.SortedMap;
import java.util.concurrent.TimeUnit;

/**
 * okHttp的工具类，建造者模式，枚举<br/>
 * 使用说明，目前只支持get/post/jsonPost
 * <p>
 * //普通get
 * OkUtil.instance("http://acheng1314.cn/api/v1/findPostsByKey/999GET")
 * .params("pageNum", 1)
 * .params("pageSize", "1")
 * .method(HttpMethod.GET)
 * .execute();
 * //普通post
 * OkUtil.instance("https://acheng1314.cn/api/v1/findPostsByKey/999POST")
 * .params("pageNum", 1)
 * .params("pageSize", "1")
 * .method(HttpMethod.POST)
 * .execute();
 * //json的post提交
 * OkUtil.instance("http://localhost:8181/admin/login")
 * .params("userName", "pc859107393")
 * .params("pwd", "9945685a392931fc746b0c5023427481")
 * .method(HttpMethod.POST)
 * .jsonPost()
 * .execute();
 * </p>
 */
public final class OkUtil {

    private final String url;
    private final HttpParam params = new HttpParam();

    private boolean isGzip = false;

    private HttpMethod method = HttpMethod.GET;

    private OkUtil(String url) {
        this.url = url;
    }

    public static OkUtil instance(String url) {
        return new OkUtil(url);
    }

    public OkUtil method(HttpMethod method) {
        this.method = method;
        return this;
    }

    public OkUtil gzip(boolean isGzip) {
        this.isGzip = isGzip;
        return this;
    }

    public OkUtil contentType(String contentType) {
        params.setContentType(contentType);
        return this;
    }

    public OkUtil params(String key, String value) {
        params.put(key, value);
        return this;
    }

    public OkUtil params(String key, List<? extends Serializable> value) {
        params.put(key, value.toString());
        return this;
    }

    public OkUtil params(String key, int value) {
        params.put(key, value);
        return this;
    }

    public OkUtil params(String key, long value) {
        params.put(key, value + "");
        return this;
    }

    public OkUtil params(String key, boolean value) {
        params.put(key, value + "");
        return this;
    }

    public OkUtil params(String key, float value) {
        params.put(key, value + "");
        return this;
    }

    public OkUtil params(String key, double value) {
        params.put(key, value + "");
        return this;
    }

    public OkUtil params(String key, char value) {
        params.put(key, value);
        return this;
    }

    /**
     * 开启jsonPost请求
     *
     * @return
     */
    public OkUtil jsonPost(Object obj) {
        params.setJson(Boolean.TRUE);
        params.setJsonBody(obj);
        return this;
    }

    public OkUtil isMultiPart() {
        params.setMultiPart();
        return this;
    }

    /**
     * 开启jsonPost请求
     *
     * @return
     */
    public OkUtil jsonPost() {
        return this.jsonPost(null);
    }

    /**
     * 添加map集合，推荐使用 Map<String,String>>
     *
     * @param map
     * @return
     */
    public OkUtil params(Map<String, Object> map) {
        if (!map.isEmpty()) {
            for (Map.Entry<String, Object> stringObjectEntry : map.entrySet()) {
                params.put(stringObjectEntry.getKey(), stringObjectEntry.getValue() + "");
            }
        }
        return this;
    }

    /**
     * 添加map集合，推荐使用 Map<String,String>>
     *
     * @param map
     * @return
     */
    public OkUtil paramsSort(SortedMap<String, String> map) {
        if (!map.isEmpty()) {
            for (Map.Entry<String, String> stringObjectEntry : map.entrySet()) {
                params.put(stringObjectEntry.getKey(), stringObjectEntry.getValue());
            }
        }
        return this;
    }

    public OkUtil params(String key, File value) {
        params.put(key, value);
        return this;
    }

    public OkUtil params(String key, byte[] value) {
        params.put(key, value);
        return this;
    }

    public void removeParam(String key) {
        params.removeParam(key);
    }

    public void removeAllParams() {
        params.clearParams();
    }

    /**
     * 建造者模式，添加请求头
     *
     * @param key   key
     * @param value value
     * @return
     */
    public OkUtil header(String key, String value) {
        params.putHeaders(key, value);
        return this;
    }

    /**
     * 建造者模式，添加请求头
     *
     * @param headers
     * @return
     */
    public OkUtil headers(Map<String, String> headers) {
        if (!CollectionUtils.isEmpty(headers)) {
            for (Map.Entry<String, String> entry : headers.entrySet()) {
                params.putHeaders(entry.getKey(), entry.getValue());
            }
        }
        return this;
    }

    /**
     * 同步执行，并返回请求响应内容
     *
     * @return
     */
    public String execute() {
        try (Response response = beforeExecute()) {
            if (null == response) {
                throw new IOException("请求失败，无响应结果！");
            }
            if (null != response.body()) {
                return response.body().string();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return null;
    }

    /**
     * 同步执行，并返回请求响应内容
     *
     * @return
     */
    public Response executeResponse() {
        try (Response response = beforeExecute()) {
            if (null == response) {
                throw new IOException("请求失败，无响应结果！");
            }
            return response;
        } catch (IOException e) {
            e.printStackTrace();
        }
        return null;
    }


    /**
     * 构造ws的请求
     *
     * @return
     */
    public WebSocket initWs(WebSocketListener listener) {
        if (TextUtil.isEmpty(url) || !(url.contains("ws://") || url.contains("wss://"))) {
            throw new IllegalArgumentException("Url can not be supported !");
        }
        OkHttpClient mOkHttpClient = new OkHttpClient.Builder()
                //设置读取超时时间
                .readTimeout(3, TimeUnit.SECONDS)
                //设置写的超时时间
                .writeTimeout(3, TimeUnit.SECONDS)
                //设置连接超时时间
                .connectTimeout(3, TimeUnit.SECONDS)
//                .pingInterval(40, TimeUnit.SECONDS)
                .build();

        //构造请求
        return mOkHttpClient.newWebSocket(initRequest(), listener);
    }


    /**
     * 构造带有ping-pong的ws请求
     *
     * @return
     */
    public WebSocket initPingWs(WebSocketListener listener) {
        if (TextUtil.isEmpty(url) || !(url.contains("ws://") || url.contains("wss://"))) {
            throw new IllegalArgumentException("Url can not be supported !");
        }
        OkHttpClient mOkHttpClient = new OkHttpClient.Builder()
                //设置读取超时时间
                .readTimeout(3, TimeUnit.SECONDS)
                //设置写的超时时间
                .writeTimeout(3, TimeUnit.SECONDS)
                //设置连接超时时间
                .connectTimeout(3, TimeUnit.SECONDS)
                .pingInterval(40, TimeUnit.SECONDS)
                .build();

        //构造请求
        return mOkHttpClient.newWebSocket(initRequest(), listener);
    }

    /**
     * 同步执行，并返回请求响应内容
     *
     * @return
     */
    public InputStream executeStream() {
        try (Response response = beforeExecute()) {
            if (null == response) {
                throw new IOException("请求失败，无响应结果！");
            }
            if (null != response.body()) {
                return response.body().byteStream();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return null;
    }

    /**
     * 同步执行，并返回请求响应内容
     *
     * @return
     */
    public byte[] executeBytes() {
        try (Response response = beforeExecute()) {
            if (null == response) {
                throw new IOException("请求失败，无响应结果！");
            }
            if (null != response.body()) {
                return response.body().bytes();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return null;
    }


    private Response beforeExecute() {
        if (TextUtil.isEmpty(url)) {
            throw new IllegalArgumentException("Url can not be null!");
        }

        //构造请求
        Request request = initRequest();

        Response response = null;
        try {
            if (isGzip) {
                response = new OkHttpClient.Builder()
                        .addInterceptor(new GzipRequestInterceptor())
                        .sslSocketFactory(SSLUtil.createSSLSocketFactory(), new SSLUtil.TrustAllManager())
                        .hostnameVerifier(new SSLUtil.TrustAllHostnameVerifier())
                        .addInterceptor(new LogInterceptor())
                        .build()
                        .newCall(request)
                        .execute();
            } else {
                response = new OkHttpClient.Builder()
                        .sslSocketFactory(SSLUtil.createSSLSocketFactory(), new SSLUtil.TrustAllManager())
                        .hostnameVerifier(new SSLUtil.TrustAllHostnameVerifier())
                        .addInterceptor(new LogInterceptor())
                        .build()
                        .newCall(request)
                        .execute();
            }
            return response;
        } catch (IOException e) {
            return null;
        }
    }

    /**
     * 构造请求，根据请求类型不同，此处应该采用工厂模式
     *
     * @return
     */
    private Request initRequest() {
        return new RequestFactory(method, params, url).initRequest();
    }

    public OkUtil body(byte[] file) {
        params.put(file);
        return this;
    }

    @SneakyThrows
    public OkUtil transferEncoding() {
        if (HttpMethod.GET.equals(method)) {
            throw new Exception("http method can not be get!");
        }
        params.setChunked();
        params.putHeaders("Transfer-Encoding", "chunked");
        return this;
    }
}
