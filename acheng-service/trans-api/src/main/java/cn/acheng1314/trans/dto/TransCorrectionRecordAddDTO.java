package cn.acheng1314.trans.dto;

import lombok.Data;

import javax.validation.constraints.NotEmpty;
import java.io.Serializable;
import java.util.List;

/**
 * @Title:
 * @Author: X-TAN
 * @Date: 2020/6/12 13:33
 */
@Data
public class TransCorrectionRecordAddDTO implements Serializable {


    @NotEmpty(message = "records不能为空")
    private List<TransCorrectionRecordAddSubDTO> records;
}
