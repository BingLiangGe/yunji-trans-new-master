package acheng1314.cn.util.okhttp.wrapper;

import acheng1314.cn.util.okhttp.model.HttpParam;
import okhttp3.Request;

public class PutRequestWrapper extends PostRequestWrapper {
    /**
     * post请求，暂不支持文件请求
     *
     * @param url
     * @param params
     */
    public PutRequestWrapper(String url, HttpParam params) {
        super(url, params);
    }


    @Override
    public Request create() {
        return new Request.Builder()
                .url(url)
                .headers(initHeaders(super.params))
                .put(super.initBody())
                .build();
    }
}
