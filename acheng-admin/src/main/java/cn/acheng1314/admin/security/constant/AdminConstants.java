package cn.acheng1314.admin.security.constant;

/**
 */
public interface AdminConstants {

	/**
	 * 密匙JWT
	 */
	String JWT_SECERT = "8677df7fc3a34e26a61c034d5ec8245d";
	/**
	 * token有效时间 24小时
	 */
	long JWT_TTL = 24 * 60 * 60 * 1000;
	/**
	 * oauth 相关前缀
	 */
	String OAUTH_PREFIX = "oauth:";
	/**
	 * 前缀
	 */
	String PROJECT_PREFIX = "admin:user_token:";
	/**
	 * http授权
	 */
	String TOKEN_HEADER = "Authorization";
	/**
	 * token
	 */
	String TOKEN_PREFIX = "Bearer ";
	/**
	 * 用户名
	 */
	String USER_NAME = "username";
	/**
	 * 密码
	 */
	String PASS_WORD = "password";

}
