package cn.acheng1314.trans.dto;

import lombok.Data;

import javax.validation.constraints.NotNull;
import java.io.Serializable;

@Data
public class CreateAsyncDocTaskPageDTO implements Serializable {

    @NotNull(message = "每页数量不能为空")
    private Integer pageSize;

    @NotNull(message = "当前页不能为空")
    private Integer pageNum;

}
