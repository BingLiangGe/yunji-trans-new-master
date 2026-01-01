package cn.acheng1314.device.dto;

import lombok.Data;

import javax.validation.constraints.NotNull;
import java.time.LocalDateTime;

@Data
public class CloudManagerMatchLogPageDTO {

    /**
     * 分页大小
     */
    @NotNull(message = "分页大小不能为空")
    private Long pageSize;

    /**
     * 当前页
     */
    @NotNull(message = "当前页不能为空")
    private Long pageNum;

    /**
     * ble地址
     */
    private String ble;

    /**
     * ic地址
     */
    private String ic;

    /**
     * 用户名
     */
    private String username;

    /**
     * 手机号
     */
    private String phone;

    /**
     * 开始时间
     */
    private LocalDateTime startTime;

    /**
     * 结束时间
     */
    private LocalDateTime endTime;
}
