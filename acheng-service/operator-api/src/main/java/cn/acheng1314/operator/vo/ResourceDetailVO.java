package cn.acheng1314.operator.vo;

import cn.acheng1314.operator.constant.DeviceResourcesEnum;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 资源详细数据
 */
@Data
public class ResourceDetailVO implements Serializable {

    /**
     * 资源id
     */
    private Long resourceId;

    /**
     * 活动介质（设备资源：RESOURCES，优惠劵：COUPON）
     */
    private String activityType;

    /**
     * 资源类型
     * VOICE("VOICE", "语音包"),
     * LOCAL("LOCAL", "归属地网盘"),
     * INTER("INTER", "国际网盘");
     *
     * @see DeviceResourcesEnum
     */
    private String resourceType;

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
    private String expireType;

    /**
     * 过期时间字符串（长期为空，天数/指定时间（2020.05.07-2020.08-07））
     */
    private String expireTimeStr;

    /**
     * 开始时间（只针对指定时间）
     */
    private LocalDateTime beginTime;

    /**
     * 结束时间（只针对指定时间）
     */
    private LocalDateTime endTime;

}
