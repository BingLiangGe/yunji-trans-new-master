package cn.acheng1314.device.vo;

import java.io.Serializable;

/**
 * 网易返回
 *
 * @author Administrator
 */
public class ImResponse implements Serializable {

    private String desc;

    private int code;

    private Info info = new Info();

    public String getDesc() {
        return desc;
    }

    public void setDesc(String desc) {
        this.desc = desc;
    }

    public int getCode() {
        return code;
    }

    public void setCode(int code) {
        this.code = code;
    }

    public Info getInfo() {
        return info;
    }

    public void setInfo(Info info) {
        this.info = info;
    }


    public static class Info implements Serializable {
        private String token;
        private String name;
        private String accid;
        private String matchCode;
        private String matchDeviceId;

        public String getToken() {
            return token;
        }

        public void setToken(String token) {
            this.token = token;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getAccid() {
            return accid;
        }

        public void setAccid(String accid) {
            this.accid = accid;
        }

        public String getMatchCode() {
            return matchCode;
        }

        public void setMatchCode(String matchCode) {
            this.matchCode = matchCode;
        }

        public String getMatchDeviceId() {
            return matchDeviceId;
        }

        public void setMatchDeviceId(String matchDeviceId) {
            this.matchDeviceId = matchDeviceId;
        }
    }
}
