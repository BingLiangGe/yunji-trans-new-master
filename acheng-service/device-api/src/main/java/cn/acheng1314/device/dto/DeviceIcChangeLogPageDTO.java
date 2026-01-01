package cn.acheng1314.device.dto;

import lombok.Data;

import javax.validation.constraints.NotNull;

@Data
public class DeviceIcChangeLogPageDTO {

    @NotNull(message = "分页大小不能为空")
    private Long pageSize;

    @NotNull(message = "当前页不能为空")
    private Long pageNum;

    /**
     * ble地址
     */
    private String ble;

    /**
     * 老ic信息
     */
    private String oldIc;

    /**
     * 新ic信息
     */
    public String newIc;

    /**
     * 开始时间
     */
    private String startTime;

    /**
     * 结束时间
     */
    private String endTime;
}
