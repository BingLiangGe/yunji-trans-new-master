package cn.acheng1314.app.security.core.authentication.mobile;

import acheng1314.cn.model.ResponseWrap;
import acheng1314.cn.util.RedisKeyFormatUtil;
import acheng1314.cn.util.RequestUtils;
import cn.acheng1314.app.security.core.properties.SecurityConstants;
import cn.acheng1314.user.vo.LoginVO;
import cn.acheng1314.data.utils.RedisUtil;
import cn.acheng1314.push.dto.SmsCodeDTO;
import cn.acheng1314.push.feign.RemotePushApi;
import cn.acheng1314.sms.config.PushConstants;
import cn.acheng1314.sms.enums.SMSTypeCodeEnum;
import com.alibaba.fastjson.JSONObject;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationServiceException;
import org.springframework.security.authentication.InternalAuthenticationServiceException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.authentication.AbstractAuthenticationProcessingFilter;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;
import org.springframework.util.StringUtils;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.Objects;

/**
 * 短信登录过滤器
 *
 * @author guaniuqaq
 *
 */
public class SmsCodeAuthenticationFilter extends AbstractAuthenticationProcessingFilter {

    private boolean postOnly = true;

    private RemotePushApi remotePushApi;

    private RedisUtil redisUtil;

    public SmsCodeAuthenticationFilter() {
        super(new AntPathRequestMatcher(SecurityConstants.DEFAULT_SIGN_IN_PROCESSING_URL_MOBILE, "POST"));
    }

    public Authentication attemptAuthentication(HttpServletRequest request, HttpServletResponse response)
            throws AuthenticationException {
        if (postOnly && !request.getMethod().equals("POST")) {
            throw new AuthenticationServiceException("Authentication method not supported: " + request.getMethod());
        }


        LoginVO loginVO = JSONObject.parseObject(RequestUtils.getParams(request).toJSONString(), LoginVO.class);
        String mobile = loginVO.getUserAccount();
        String requestCode = loginVO.getSmsCode();
        if (mobile == null) {
            mobile = "";
        }

        mobile = mobile.trim();

        validate(mobile, requestCode);

        SmsCodeAuthenticationToken authRequest = new SmsCodeAuthenticationToken(loginVO);

        setDetails(request, authRequest);

        return this.getAuthenticationManager().authenticate(authRequest);
    }


    protected void setDetails(HttpServletRequest request, SmsCodeAuthenticationToken authRequest) {
        authRequest.setDetails(authenticationDetailsSource.buildDetails(request));
    }

    /**
     * 校验验证码
     * @throws InternalAuthenticationServiceException
     */
    public void validate(String mobile, String requestCode) throws InternalAuthenticationServiceException {
        if (StringUtils.isEmpty(mobile)) {
            throw new InternalAuthenticationServiceException("手机号不能为空");
        }
        SmsCodeDTO smsCodeDTO = new SmsCodeDTO();
        smsCodeDTO.setPhone(mobile);
        smsCodeDTO.setSmsType(SMSTypeCodeEnum.REGISTER.getKey());
        ResponseWrap<String> codeResponse = remotePushApi.getCode(smsCodeDTO);
        if (codeResponse.getCode().equals(HttpStatus.NOT_FOUND.value())) {
            throw new InternalAuthenticationServiceException("验证码已过期，请重新获取");
        }
        if (!codeResponse.getCode().equals(HttpStatus.OK.value())) {
            throw new InternalAuthenticationServiceException(codeResponse.getMsg());
        }
        this.validateCode(requestCode, codeResponse.getData());
        redisUtil.del(RedisKeyFormatUtil.generateSmsKey(PushConstants.serviceName, mobile, SMSTypeCodeEnum.REGISTER.getCode()));
    }

    public void validateCode(String requestCode, String code) {

        if (StringUtils.isEmpty(requestCode)) {
            throw new InternalAuthenticationServiceException("验证码的值不能为空");
        }

        if (Objects.equals(code, null)) {
            throw new InternalAuthenticationServiceException("验证码不存在");
        }

        if (!Objects.equals(code, requestCode)) {
            throw new InternalAuthenticationServiceException("验证码不匹配");
        }
    }

    public void setRemotePushApi(RemotePushApi remotePushApi) {
        this.remotePushApi = remotePushApi;
    }

    public void setRedisUtil(RedisUtil redisUtil) {
        this.redisUtil = redisUtil;
    }
}
