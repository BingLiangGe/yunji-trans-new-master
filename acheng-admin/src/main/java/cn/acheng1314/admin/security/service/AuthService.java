/**
 * 
 */
package cn.acheng1314.admin.security.service;

import org.springframework.security.core.Authentication;

import javax.servlet.http.HttpServletRequest;

/**
 * @author guaniuqaq
 *
 */
public interface AuthService {
	
	boolean hasPermission(HttpServletRequest request, Authentication authentication);

}
