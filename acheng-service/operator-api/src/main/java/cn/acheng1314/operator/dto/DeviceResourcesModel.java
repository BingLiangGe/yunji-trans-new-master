package cn.acheng1314.operator.dto;

import cn.acheng1314.operator.annotations.CheckEnumParam;
import cn.acheng1314.operator.annotations.CheckExpireTime;
import cn.acheng1314.operator.constant.DeviceResourcesEnum;
import cn.acheng1314.operator.constant.ExpireTypeEnum;
import lombok.Data;

import java.io.Serializable;

/**
 * 设备资源请求参数
 */
@Data
public class DeviceResourcesModel implements Serializable {

    /**
     * 设备资源类型
     * VOICE("VOICE", "语音包"),
     * LOCAL("LOCAL", "归属地网盘"),
     * INTER("INTER", "国际网盘");
     *
     * @see cn.acheng1314.operator.constant.DeviceResourcesEnum
     */
    @CheckEnumParam(message = "设备资源类型不合法！", clazz = DeviceResourcesEnum.class)
    private String resourcesType;

    /**
     * 时长（秒），容量（G）
     */
    private Integer size;

    /**
     * 过期时间类型
     * LONG_TERM：长期
     * SPECIFY_TIME：指定时间
     * EXPIRE_DATE：获取后有效天数
     *
     * @see cn.acheng1314.operator.constant.ExpireTypeEnum
     */
    @CheckEnumParam(message = "过期时间类型不合法！", clazz = ExpireTypeEnum.class)
    private String expireType;

    /**
     * 过期时间字符串（长期为空，天数/指定时间（2020.05.07-2020.08-07））
     */
    @CheckExpireTime
    private String expireTimeStr;

}
