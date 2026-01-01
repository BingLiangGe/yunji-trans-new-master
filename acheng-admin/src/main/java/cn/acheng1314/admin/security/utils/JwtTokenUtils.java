package cn.acheng1314.admin.security.utils;

import cn.acheng1314.admin.security.constant.AdminConstants;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;

import java.util.Date;
import java.util.HashMap;

/**
 * Created by echisan on 2018/6/23
 */
public class JwtTokenUtils {

    // 角色的key
    private static final String ROLE_CLAIMS = "rol";

    // 创建token
    public static String createToken(String username,String role, boolean isRememberMe) {
//        long expiration = isRememberMe ? EXPIRATION_REMEMBER : EXPIRATION;
        long expiration = AdminConstants.JWT_TTL;

        HashMap<String, Object> map = new HashMap<>();
        map.put(ROLE_CLAIMS, role);
        return Jwts.builder()
                .signWith(SignatureAlgorithm.HS512, AdminConstants.JWT_SECERT)
                .setClaims(map)
//                .setIssuer(ISS)
                .setSubject(username)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + expiration * 1000))
                .compact();
    }

    // 从token中获取用户名
    public static String getUsername(String token){
        return getTokenBody(token).getSubject();
    }

    // 获取用户角色
    public static String getUserRole(String token){
        return (String) getTokenBody(token).get(ROLE_CLAIMS);
    }

    // 是否已过期
    public static boolean isExpiration(String token) {
        try {
            return getTokenBody(token).getExpiration().before(new Date());
        } catch (ExpiredJwtException e) {
            return true;
        }
    }

    private static Claims getTokenBody(String token){
        return Jwts.parser()
                .setSigningKey(AdminConstants.JWT_SECERT)
                .parseClaimsJws(token)
                .getBody();
    }
}
