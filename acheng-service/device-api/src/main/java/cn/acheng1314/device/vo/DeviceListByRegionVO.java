package cn.acheng1314.device.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class DeviceListByRegionVO {

    private Integer regionId;

    private String regionName;

    private Boolean vipStatus;

    private LocalDateTime vipEndTime;

    private List<DeviceListVO> deviceVO;

    //网盘容量
    private BigDecimal diskSize;

    //网盘已用大小
    private BigDecimal usedSize;

    //优惠券大小
    private Integer couponsSize;
}
