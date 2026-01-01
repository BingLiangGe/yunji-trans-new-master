package cn.acheng1314.device.vo;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 设备资源信息，优惠劵，语音包，本地网盘，以及国际网盘数据
 */
@Data
public class DeviceResourceVO implements Serializable {
    /**
     * 区域id
     */
    private Integer regionId;

    private List<CouponInfo> couponInfoList;

    /**
     * 语音包数据
     */
    private VoiceBalanceModel voiceBalanceModel;

    /**
     * 网盘数据
     */
    private List<SkyDriveBalanceModel> skyDriveBalanceList;


}
