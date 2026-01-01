package cn.acheng1314.trans.dto;

import lombok.Data;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.List;

/**
 * @Title:
 * @Author: X-TAN
 * @Date: 2020/6/12 13:33
 */
@Data
public class TransCorrectionRecordUpdateDTO implements Serializable {

    @NotNull(message = "id不能为空")
    private Integer id;

}
