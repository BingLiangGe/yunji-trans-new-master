package cn.acheng1314.admin.security.entity;

import lombok.Data;

import java.io.Serializable;

@Data
public class JwtResponse implements Serializable {
    private String token;
    private Long id;
    private String username;
    private long expire;

    public JwtResponse() {
    }

    public JwtResponse(String token, String username, Long id, long expire) {
        this.token = token;
        this.username = username;
        this.id = id;
        this.expire = expire;
    }
}