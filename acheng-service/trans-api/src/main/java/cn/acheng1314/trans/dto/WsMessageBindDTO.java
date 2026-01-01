package cn.acheng1314.trans.dto;

import cn.acheng1314.trans.enums.WebSocketServerEnum;
import io.swagger.annotations.ApiModel;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;

import java.io.Serializable;

@Data
@ApiModel("ws服务绑定数据实体")
public class WsMessageBindDTO implements Serializable {
    private String ip;

    private String deviceTag;

    private String regionId;

    private String version;

    private WebSocketServerEnum serverEnum;

    public String getIp() {
        return StringUtils.isBlank(ip) ? "127.0.0.1" : ip;
    }

}
