package cn.acheng1314.user.dto;

import lombok.Data;

import javax.validation.constraints.NotNull;
import java.time.LocalDate;

@Data
public class LoginFailedRecordPageDTO {

    @NotNull(message = "每页数量不能为空")
    private Integer pageSize;

    @NotNull(message = "当前页不能为空")
    private Integer pageNum;

    //手机号
    private String mobile;

    //反馈类型 0-登录问题 1-获取验证码问题 2-账号其他问题 3-设备问题 4-翻译问题 5-充值问题
    private Integer type;

    //设备类型id
    private Integer deviceType;

    //设备号
    private String deviceTag;

    //开始时间
    private LocalDate startDate;

    //结束时间
    private LocalDate endDate;

    //处理状态 0-未处理 1-已处理
    private String status;

}
