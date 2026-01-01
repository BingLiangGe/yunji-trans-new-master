package acheng1314.cn.util.okhttp.wrapper;


import acheng1314.cn.util.okhttp.model.HttpParam;
import acheng1314.cn.util.okhttp.utils.MyRequestBody;
import lombok.extern.slf4j.Slf4j;
import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.Request;
import okhttp3.RequestBody;
import org.apache.commons.lang3.StringUtils;

import java.io.File;
import java.util.Map;
import java.util.Set;

/**
 * post请求包装
 *
 * @author cheng
 */
@Slf4j
public class PostRequestWrapper implements RequestWrapper {

    protected final String url;
    protected final HttpParam params;

    /**
     * post请求，暂不支持文件请求
     *
     * @param url
     * @param params
     */
    public PostRequestWrapper(String url, HttpParam params) {
        this.url = url;
        this.params = params;
    }

    @Override
    public Request create() {
        return new Request.Builder()
                .url(url)
                .headers(initHeaders(params))
                .post(initBody())
                .build();
    }

    protected RequestBody initBody() {
        RequestBody body = null;
        if (!params.isHasFile()) {
            if (!params.isJson()) {
                body = MyRequestBody.create(
                        StringUtils.isBlank(params.getContentType()) ? "application/x-www-form-urlencoded" : params.getContentType(),
                        params.getParams().toString());
            } else {
                body = RequestBody.create(MediaType.parse("application/json"), params.getJsonBody());
            }
        } else {
            Set<Map.Entry<String, Object>> entries = params.getParamsEntries().entrySet();
            //有文件且参数集合为空，说明塞入了文件流
            if (entries.isEmpty()) {
                if (params.isChunked()) {
                    log.info("okhttp -> push Block");
                    body = MyRequestBody.createBlock(params.getContentType(), params.getBytes());
                } else {
                    body = MyRequestBody.create(params.getContentType(), params.getBytes());
                }
            }
            if (params.getParamsEntries().size() > 1 || params.isMultiPart) {
                MultipartBody.Builder builder = new MultipartBody.Builder();
                builder.setType(MediaType.parse("multipart/form-data"));
                //创建文件请求体
                for (Map.Entry<String, Object> entry : entries) {
                    if (entry.getValue() instanceof File) {
                        builder.addFormDataPart(entry.getKey(), entry.getKey(), RequestBody.create(MultipartBody.FORM, (File) entry.getValue()));
                    } else if (entry.getValue() instanceof byte[]){
                        builder.addFormDataPart(entry.getKey(), entry.getKey(), RequestBody.create(MultipartBody.FORM, (byte[]) entry.getValue()));
                    }else {
                        builder.addFormDataPart(entry.getKey(), (String) entry.getValue());
                    }
                }

                body = builder.build();
            } else {
                for (Map.Entry<String, Object> entry : entries) {
                    body = MyRequestBody.create((File) entry.getValue());
                }
            }
        }
        return body;
    }

}