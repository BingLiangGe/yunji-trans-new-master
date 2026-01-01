/**
 *
 */
package cn.acheng1314.app.security.core.properties;

/**
 * @author guaniuqaq
 *
 */
public interface SecurityConstants {

    /**
     * 默认的处理验证码的url前缀
     */
    String DEFAULT_VALIDATE_CODE_URL_PREFIX = "/code";

    /**
     * 验证码绑定url
     */
    String VALIDATE_CODE_BINDING_URL_PREFIX = "/code/binding";
    /**
     * 当请求需要身份认证时，默认跳转的url
     */
    String DEFAULT_UNAUTHENTICATION_URL = "/authentication/require";
    /**
     * 登出
     */
    String DEFAULT_LOGOUT_URL = "/authentication/logout";

    /**
     * 核对验证码并且返回安全码
     */
    String CHECK_CODE_BY_UPDATE = "/cloud/manager/user/checkCodeByUpdate";
    /**
     * 默认的用户名密码登录请求处理url
     */
    String SIGN_IN_PROCESSING_URL_PASSWORD = "/authentication/password";
    /**
     * 创蓝一键登录
     */
    String FLASH_MOBILE_URL = "/authentication/flash/mobile";

    String FLASH_MOBILE_TOKEN = "mobileToken";
    /**
     * 设置密码url
     */
    String DEFAULT_SET_PASSWORD_URL = "/admin/human/setPassword";
    /**
     * 默认的手机验证码登录请求处理url
     */
    String DEFAULT_SIGN_IN_PROCESSING_URL_MOBILE = "/authentication/mobile";

    /**
     * 校验openId是否拥有账号
     */
    String CHECK_OPEN_ID_HAS_USER = "/cloud/manager/user/checkOpenId";

    /**
     * 微信登陆url
     */
    String DEFAULT_WE_CHAT_URL = "/authentication/wechat";

    /**
     * 默认的OPENID登录请求处理url
     */
    String DEFAULT_SIGN_IN_PROCESSING_URL_OPENID = "/authentication/openid";
    /**
     * 默认登录页面
     */
    String DEFAULT_SIGN_IN_PAGE_URL = "/yunji-signIn.html";
    /**
     * 验证图片验证码时，http请求中默认的携带图片验证码信息的参数的名称
     */
    String DEFAULT_PARAMETER_NAME_CODE_IMAGE = "imageCode";
    /**
     * 验证短信验证码时，http请求中默认的携带短信验证码信息的参数的名称
     */
    String DEFAULT_PARAMETER_NAME_CODE_SMS = "smsCode";
    /**
     * 验证短信验证码时，http请求中默认的携带短信验证码信息的参数的名称
     */
    String DEFAULT_PARAMETER_COUNTRY_CODE_SMS = "countryCode";
    /**
     * 发送短信验证码 或 验证短信验证码时，传递手机号的参数的名称
     */
    String DEFAULT_PARAMETER_NAME_MOBILE = "mobile";
    /**
     * 发送短信时国家区号
     */
    String DEFAULT_PARAMETER_NAME_COUNTRY_CODE = "countryCode";
    /**
     * openid参数名
     */
    String DEFAULT_PARAMETER_NAME_OPENID = "openId";
    /**
     * providerId参数名
     */
    String DEFAULT_PARAMETER_NAME_PROVIDERID = "providerId";
    /**
     * session失效默认的跳转地址
     */
    String DEFAULT_SESSION_INVALID_URL = "/yunJi-session-invalid.html";
    /**
     * 获取第三方用户信息的url
     */
    String DEFAULT_SOCIAL_USER_INFO_URL = "/social/user";

    /**
     * 默认的用户注册url
     */
    String DEFAULT_USER_REGISTER_URL = "/user/register";

    /**
     * 忘记密码发送短信url
     */
    String FORGET_PASSWORD_SEND_MSG = "/cloud/manager/user/sendCode";

    /**
     * 忘记密码核对验证码url
     */
    String FORGET_PASSWORD_CHECK_MSG = "/cloud/manager/user/checkCode";

    /**
     * 忘记密码修改密码
     */
    String FORGET_PASSWORD_MODIFY = "/cloud/manager/user/modifyPasswordByCode";

    /**
     * 意见反馈
     */
    String FAILED_RECORD = "/login/failed/record/add";

    /**
     * 获取分享数据
     */
    String SHARE_URL = "/app/share/getDate";

    /**
     * 下载分享地址
     */
    String SHARE_DOWNLOAD_URL = "/app/share/downloadText";

    /**
     * 转换文件格式
     */
    String CONVERT_AUDIO_URL = "/audio/format/convert";

//    /**
//     * 微信openId
//     */
//    String WECHAT_OPEN_ID = "openId";
//
//    /**
//     * 微信昵称
//     */
//    String WECHAT_NICK_NAME = "nickName";
//
//    /**
//     * 微信性别
//     */
//    String WECHAT_PARAM_SEX = "sex";
//
//    /**
//     * 微信省份
//     */
//    String WECHAT_PARAM_PROVINCE = "province";
//
//    /**
//     * 微信城市
//     */
//    String WECHAT_PARAM_CITY = "city";
//
//    /**
//     * 微信头像
//     */
//    String WECHAT_PARAM_HEAD_IMG_URL = "headImgUrl";
//
//    /**
//     * 微信特权信息
//     */
//    String WECHAT_PARAM_PRIVILEGE = "privilege";
//
//    /**
//     * 微信唯一标识
//     */
//    String WECHAT_PARAM_UNION_ID = "unionId";
}
