package cn.acheng1314.yunji.auth;

import acheng1314.cn.exceptions.BusinessException;
import acheng1314.cn.util.StringUtils;
import acheng1314.cn.util.okhttp.HttpMethod;
import acheng1314.cn.util.okhttp.OkUtil;
import cn.acheng1314.yunji.bean.AuthBean;
import cn.acheng1314.yunji.bean.AuthResult;
import com.alibaba.fastjson.JSONObject;
import org.springframework.http.HttpStatus;

public class AuthUtil {

    /**
     * 获取认证信息
     *
     * @param url
     * @param bean
     * @return
     */
    public static AuthResult.AuthDataBean auth(String url, String appId, String secretKey) {
        String authStrResult = OkUtil.instance(url).method(HttpMethod.POST)
                .jsonPost(new AuthBean(appId, secretKey))
                .execute();
        if (StringUtils.isEmpty(authStrResult)) throw new BusinessException("获取【云集开放平台】token失败！返回内容:" + authStrResult);

        AuthResult authResult = JSONObject.parseObject(authStrResult, AuthResult.class);

        if (null == authResult || null == authResult.getCode() || HttpStatus.OK.value() != authResult.getCode()) {
            throw new BusinessException("获取【云集开放平台】token失败！返回内容:" + authStrResult);
        }
        return authResult.getData();
    }
}
