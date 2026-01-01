package cn.acheng1314.admin.security.utils;

import lombok.experimental.UtilityClass;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

/**
 * 系统工具类
 */
@UtilityClass
public class SysLogUtils {
	/**
	 * 获取用户名称
	 *
	 * @return username
	 */
	public static String getUsername() {
		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
		if (authentication == null) {
			return null;
		}
		return authentication.getName();
	}

	/**
	 * 退出登录
	 */
	public static void clearContext() {
		SecurityContextHolder.clearContext();
	}

}
