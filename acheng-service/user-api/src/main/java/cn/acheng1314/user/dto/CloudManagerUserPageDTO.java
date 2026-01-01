package cn.acheng1314.user.dto;

import lombok.Data;

import javax.validation.constraints.NotNull;

@Data
public class CloudManagerUserPageDTO {

    @NotNull(message = "每页数量不能为空")
    private Long pageSize;

    @NotNull(message = "当前页不能为空")
    private Long pageNum;

    private Integer regionId;       //渠道id

    private Integer deviceTypeId;   //设备类型id

    private String deviceTag;       //设备唯一标识

    private String startDate; //开始时间
    private String endDate; //结束时间

    private Integer deviceActivityState;    //设备激活状态 0 - 未激活 1 激活
    private Integer userState;      //用户状态 默认 0 禁用 1 正常

}
