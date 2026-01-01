package cn.acheng1314.app.security.core.properties;

import lombok.Data;
import lombok.ToString;

/**
 * QQ登录配置项
 * 
 * 
 * @author guaniuqaq
 *
 */
@Data
@ToString
public class QQProperties{
	
	/**
	 * 第三方id，用来决定发起第三方登录的url，默认是 qq。
	 */
	private String providerId = "qq";

	private String appId;

	private String appSecret;

}
