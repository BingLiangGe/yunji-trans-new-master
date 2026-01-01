package cn.acheng1314.device.vo;

import com.alibaba.fastjson.JSONObject;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class DeviceSdkVersionVO implements Serializable {

    /**
     * 主键
     */
    private Integer id;

    /**
     * 版本号
     */
    private String version;

    /**
     * 秘钥
     */
    private String key;

    /**
     * 秘钥组
     *
     * @
     */
    private List<JSONObject> aesGroup;
    /**
     * 秘钥动态码组
     */
    private List<Integer[]> keyLocationGroup;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 修改时间
     */
    private LocalDateTime updateTime;

}
