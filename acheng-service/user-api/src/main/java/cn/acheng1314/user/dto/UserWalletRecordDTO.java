package cn.acheng1314.user.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class UserWalletRecordDTO {

    private String userId;
    private String businessType;    //业务类型
    private String deviceTag;

    private Long pageSize;
    private Long pageNum;

    private String startDate; //开始时间
    private String endDate; //结束时间


}
