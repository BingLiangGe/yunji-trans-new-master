/**
 * 
 */
package cn.acheng1314.app.security.core.properties;

import lombok.Data;
import lombok.ToString;

/**
 * 社交登录配置项
 * @author guaniuqaq
 *
 */
@Data
@ToString
public class SocialProperties {
	
	/**
	 * 社交登录功能拦截的url
	 */
	private String filterProcessesUrl = "/auth";

	private QQProperties qq = new QQProperties();
	
	private WeixinProperties weixin = new WeixinProperties();


}
