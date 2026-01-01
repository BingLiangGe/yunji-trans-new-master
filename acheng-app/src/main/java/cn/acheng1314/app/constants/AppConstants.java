package cn.acheng1314.app.constants;

public interface AppConstants {

    String APP_REDIS_GLOBAL_PREFIX = "app:";

    String USER_TOKEN_PREFIX = "app:user_token:";

    String USER_NAME_TOKEN_PREFIX = "uname_to_access";

    /**
     * oauth 相关前缀
     */
    String OAUTH_PREFIX = "oauth:";

    /**
     * 修改密码code
     */
    String USER_SECURITY_CODE_PASSWORD_PREFIX = APP_REDIS_GLOBAL_PREFIX.concat("user:security:code:password:");

    /**
     * 修改账号code
     */
    String USER_SECURITY_CODE_MOBILE_PREFIX = APP_REDIS_GLOBAL_PREFIX.concat("user:security:code:mobile:");

    String USER_WECHAT_ACCESS_TOKEN = APP_REDIS_GLOBAL_PREFIX.concat("user:wechat:token:access:");
}
