package cn.acheng1314.trans.dto;

import lombok.Data;

import javax.validation.constraints.NotNull;
import java.io.Serializable;

@Data
public class TagBlackListDTO implements Serializable {

    /**
     * 页码
     */
    @NotNull(message = "pageNum不能为空")
    private Integer pageNum;

    /**
     * 页数据大小
     */
    @NotNull(message = "pageSize不能为空")
    private Integer pageSize;

}
