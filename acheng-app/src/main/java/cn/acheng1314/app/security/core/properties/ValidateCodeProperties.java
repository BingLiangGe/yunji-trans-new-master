/**
 * 
 */
package cn.acheng1314.app.security.core.properties;

/**
 * 验证码配置
 * @author guaniuqaq
 *
 */
public class ValidateCodeProperties {
	
	/**
	 * 短信验证码配置
	 */
	private SmsCodeProperties sms = new SmsCodeProperties();

	public SmsCodeProperties getSms() {
		return sms;
	}

	public void setSms(SmsCodeProperties sms) {
		this.sms = sms;
	}
	
}
