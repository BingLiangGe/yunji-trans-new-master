package cn.acheng1314.app.cache;

import acheng1314.cn.exceptions.ValidFailedException;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.app.config.WeChatConfig;
import cn.acheng1314.app.constants.AppConstants;
import cn.acheng1314.app.vo.WeChatRefreshResponse;
import cn.acheng1314.pay.config.WxPayConfig;
import cn.acheng1314.user.feign.RemoteCloudManagerUserApi;
import cn.acheng1314.user.vo.CloudManagerWeChatVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

@Component
public class WeChatTokenCache {

    @Autowired
    private RedisTemplate<String, String> template;

    @Autowired
    private RemoteCloudManagerUserApi remoteCloudManagerUserApi;

    @Autowired
    private WxPayConfig wxPayConfig;

    /**
     * 获取微信登陆token
     * @param userId
     * @return
     */
    public String getAccessToken(String userId) {
        return Optional.ofNullable(template.opsForValue().get(AppConstants.USER_WECHAT_ACCESS_TOKEN.concat(userId)))
                .orElseGet(() -> {
                    ResponseWrap<CloudManagerWeChatVO> weChat = remoteCloudManagerUserApi.getWeChat(userId);
                    if (!Objects.equals(weChat.getCode(), HttpStatus.OK.value())){
                        throw new ValidFailedException(weChat.getMsg());
                    }
                    CloudManagerWeChatVO data = weChat.getData();
                    WeChatRefreshResponse weChatRefreshResponse = WeChatConfig.refreshToken(wxPayConfig.getAppId(), data.getRefreshToken());
                    String accessToken = weChatRefreshResponse.getAccessToken();
                    template.opsForValue().set(AppConstants.USER_WECHAT_ACCESS_TOKEN.concat(userId), accessToken, weChatRefreshResponse.getExpiresIn()-60, TimeUnit.SECONDS);
                    return accessToken;
                }
        );
    }

    public void setAccessToken(String userId, String accessToken, Integer expiresIn){
        template.opsForValue().set(AppConstants.USER_WECHAT_ACCESS_TOKEN.concat(userId), accessToken, expiresIn-60, TimeUnit.SECONDS);
    }

}
