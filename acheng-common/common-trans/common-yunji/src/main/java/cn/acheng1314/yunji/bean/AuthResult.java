package cn.acheng1314.yunji.bean;

import lombok.Data;

import java.io.Serializable;

@Data
public class AuthResult implements Serializable {

    private Integer code;

    private String msg;

    private AuthDataBean data;

    @Override
    public String toString() {
        return "AuthResult{" +
                "code=" + code +
                ", msg='" + msg + '\'' +
                ", data=" + (data == null ? null : data.toString()) +
                '}';
    }

    public static class AuthDataBean implements Serializable {
        private String authentication;

        private String refreshAuthentication;

        private Long expiresTime;

        private Long refreshExpiresTime;

        public String getAuthentication() {
            return authentication;
        }

        public void setAuthentication(String authentication) {
            this.authentication = authentication;
        }

        public String getRefreshAuthentication() {
            return refreshAuthentication;
        }

        public void setRefreshAuthentication(String refreshAuthentication) {
            this.refreshAuthentication = refreshAuthentication;
        }

        public Long getExpiresTime() {
            return expiresTime;
        }

        public void setExpiresTime(Long expiresTime) {
            this.expiresTime = expiresTime;
        }

        public Long getRefreshExpiresTime() {
            return refreshExpiresTime;
        }

        public void setRefreshExpiresTime(Long refreshExpiresTime) {
            this.refreshExpiresTime = refreshExpiresTime;
        }

        @Override
        public String toString() {
            return "AuthDataBean{" +
                    "authentication='" + authentication + '\'' +
                    ", refreshAuthentication='" + refreshAuthentication + '\'' +
                    ", expiresTime=" + expiresTime +
                    ", refreshExpiresTime=" + refreshExpiresTime +
                    '}';
        }
    }
}
