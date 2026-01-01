/**
 * 
 */
package cn.acheng1314.app.security.core.properties;

/**
 * 认证服务器注册的第三方应用配置项
 * 
 * @author guaniuqaq
 *
 */
public class OAuth2ClientProperties {
	
	/**
	 * 第三方应用appId
	 */
	private String clientId;
	/**
	 * 第三方应用appSecret
	 */
	private String clientSecret;
	/**
	 * 针对此应用发出的token的有效时间
	 */
	private int accessTokenValidateSeconds = 7200;
	/**
	 * refreshToken有效时间
	 */
	private int refreshTokenValidateSeconds = 2592000;

	private String[] scopes;

	public String getClientId() {
		return clientId;
	}

	public void setClientId(String clientId) {
		this.clientId = clientId;
	}

	public String getClientSecret() {
		return clientSecret;
	}

	public void setClientSecret(String clientSecret) {
		this.clientSecret = clientSecret;
	}

	public int getAccessTokenValidateSeconds() {
		return accessTokenValidateSeconds;
	}

	public void setAccessTokenValidateSeconds(int accessTokenValidateSeconds) {
		this.accessTokenValidateSeconds = accessTokenValidateSeconds;
	}

	public int getRefreshTokenValidateSeconds() {
		return refreshTokenValidateSeconds;
	}

	public void setRefreshTokenValidateSeconds(int refreshTokenValidateSeconds) {
		this.refreshTokenValidateSeconds = refreshTokenValidateSeconds;
	}

	public String[] getScopes() {
		return scopes;
	}

	public void setScopes(String[] scopes) {
		this.scopes = scopes;
	}
}
