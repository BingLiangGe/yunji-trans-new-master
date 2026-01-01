package cn.acheng1314.trans.dto.ws;

import com.alibaba.fastjson.JSON;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.http.HttpStatus;

import java.util.Objects;

@NoArgsConstructor
@AllArgsConstructor
@Builder
@Data
public class BaseModel {

    /**
     * 消息主题
     */
    private String action;

    /**
     * 业务code（用于扣费）
     */
    private String model;

    /**
     * 业务标记（start，end）
     */
    private String payFlag;

    /**
     * 业务消息体（JSON）
     */
    private Object data;

    /**
     * 返回码
     */
    private Integer code = HttpStatus.OK.value();

    /**
     * 返回消息
     */
    private String msg = "SUCCESS";

    /**
     * 该topic业务请求唯一标识
     */
    private String seq;

    /**
     * 调用的系统接口版本号
     */
    private String version;

    private String receiver;

    /**
     * 认证秘钥
     */
    private String token;

    public String toJSONString() {
        return JSON.toJSONString(this);
    }
}
