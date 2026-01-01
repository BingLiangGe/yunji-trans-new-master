package cn.acheng1314.trans.websoket.direct.core.abstracts;

import acheng1314.cn.exceptions.BusinessException;
import cn.acheng1314.wangyou.utils.WangYouHmacSha1;
import cn.acheng1314.wangyou.utils.WangYouMD5Util;
import com.google.common.base.Charsets;
import lombok.extern.slf4j.Slf4j;
import okhttp3.HttpUrl;
import org.apache.commons.lang3.StringUtils;

import java.io.UnsupportedEncodingException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URLEncoder;
import java.security.SignatureException;
import java.util.Objects;

/**
 * 抽象的网优链接
 */
@Slf4j
public abstract class AbstractWangYouWsClient extends AbstractClient {

    private final String appId;
    private final String apiKey;
    private final String url;

    public AbstractWangYouWsClient(String appId, String apiKey, String url) {
        this.appId = appId;
        this.apiKey = apiKey;
        this.url = url;
        super.init(initUrl());
    }

    protected String initUrl() {
        long timeTag = System.currentTimeMillis();
        String md5Str = WangYouMD5Util.md5(this.appId + timeTag);
        if (StringUtils.isBlank(md5Str)) throw new BusinessException("网优构建签名异常！");
        try {
            String sign = URLEncoder.encode(WangYouHmacSha1.hmacSHA1Encrypt(md5Str, apiKey), Charsets.UTF_8.name());
            HttpUrl httpUrl = Objects.requireNonNull(HttpUrl.parse(url))
                    .newBuilder()
                    .addQueryParameter("signa", sign)
                    .addQueryParameter("ts", Long.toString(timeTag))
                    .addQueryParameter("appid", this.appId).build();
            URI uri = new URI(httpUrl.toString().replace("http://", "ws://").replace("https://", "wss://"));
            return uri.toString();
        } catch (SignatureException | URISyntaxException | UnsupportedEncodingException e) {
            throw new BusinessException("签名异常:", e);
        }
    }
}