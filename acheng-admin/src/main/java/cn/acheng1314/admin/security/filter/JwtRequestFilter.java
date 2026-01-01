package cn.acheng1314.admin.security.filter;

import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.admin.security.constant.AdminConstants;
import cn.acheng1314.admin.security.service.impl.UserDetailsServiceImpl;
import cn.acheng1314.admin.security.utils.JwtTokenUtils;
import cn.acheng1314.data.utils.RedisUtil;
import com.alibaba.fastjson.JSONObject;
import io.jsonwebtoken.ExpiredJwtException;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import javax.servlet.FilterChain;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 */
@Slf4j
@Component
public class JwtRequestFilter extends OncePerRequestFilter {
    @Autowired
    private UserDetailsServiceImpl userDetailsService;
    @Autowired
    private RedisUtil redisUtil;

    @SneakyThrows
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain) {
        try {
            String jwtToken = request.getHeader(AdminConstants.TOKEN_HEADER);
            if (jwtToken != null && jwtToken.startsWith(AdminConstants.TOKEN_PREFIX)) {
                String authToken = jwtToken.substring(AdminConstants.TOKEN_PREFIX.length());

                String username  = JwtTokenUtils.getUsername(authToken);
                Object obj = redisUtil.get(AdminConstants.PROJECT_PREFIX + AdminConstants.OAUTH_PREFIX + username);
                //判断redis中token是否已过期
                if (null == obj) {
                    log.info("JWT Token has expired");
                    writeResponse(response,"token过期",HttpStatus.UNAUTHORIZED);
                    return;
                }
                String token = String.valueOf(obj);
                //判断登录上传token与redis中token是否相等
                if (!StringUtils.equals(authToken,token)) {
                    log.info("your account was login other device");
                    writeResponse(response,"your account was login other device",HttpStatus.UNAUTHORIZED);
                    return;
                }
                if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                    UserDetails userDetails = userDetailsService.loadUserByUsername(username);
                    if (userDetails != null) {
                        UsernamePasswordAuthenticationToken authentication =
                                new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
                        authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                        SecurityContextHolder.getContext().setAuthentication(authentication);
                    }
                }
            }
        }catch (IllegalArgumentException e) {
            log.info("Unable to get JWT Token");
            writeResponse(response,"token无效",HttpStatus.UNAUTHORIZED);
            return;
        } catch (ExpiredJwtException e) {
            log.info("JWT Token has expired");
            writeResponse(response,"token失效",HttpStatus.UNAUTHORIZED);
            return;
        } catch (Exception e) {
            log.info(e.getMessage());
            writeResponse(response,e.getMessage(),HttpStatus.UNAUTHORIZED);
            return;
        }
        chain.doFilter(request, response);
    }

    private void writeResponse(HttpServletResponse response, String msg, HttpStatus httpStatus) throws IOException {
        response.setCharacterEncoding("UTF-8");
        response.setContentType("application/json; charset=utf-8");
        response.setStatus(HttpServletResponse.SC_OK);
        ResponseWrap<Object> wrap = ResponseWrap.instance().wrap(httpStatus, msg);
        response.getWriter().println(JSONObject.toJSONString(wrap));
        response.getWriter().flush();
    }

}