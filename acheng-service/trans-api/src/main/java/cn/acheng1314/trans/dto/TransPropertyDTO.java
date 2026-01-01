package cn.acheng1314.trans.dto;

import lombok.Getter;
import lombok.Setter;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.time.LocalDate;

/**
 * @Title:
 * @Author: X-TAN
 * @Date: 2020/4/16 17:01
 */
@Getter
@Setter
public class TransPropertyDTO implements Serializable {

    private Integer id;

    @NotNull(message = "channelId不能为空")
    private Integer channelId;

    @NotBlank(message = "data不能为空")
    private String data;

    @NotNull(message = "expiredTime不能为空")
    private LocalDate expiredTime;

    @NotNull(message = "status不能为空")
    private Boolean status;

    @NotBlank(message = "name不能为空")
    private String name;

}
