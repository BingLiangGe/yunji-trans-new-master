package cn.acheng1314.trans.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.io.Serializable;

/**
 * @Title: APP查询云文件列表
 * @Author: X-TAN
 * @Date: 2020/7/7 15:38
 */
@Data
public class APPAsyncTransferPageDTO implements Serializable {

    /**
     * 用户id
     */
    @NotBlank(message = "用户id不能为空")
    private String userId;

    @NotBlank(message = "页码不能为空")
    private Integer pageNum;

    @NotBlank(message = "一页数量不能为空")
    private Integer pageSize;

}
