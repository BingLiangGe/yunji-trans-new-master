package cn.acheng1314.trans.dto;

import lombok.Data;

import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * @Title:
 * @Author: X-TAN
 * @Date: 2020/6/12 13:33
 */
@Data
public class TransCorrectionRecordPageDTO implements Serializable {

    @NotNull(message = "列表查询必须有每页条数！")
    private Long pageSize;

    @NotNull(message = "列表查询必须有页码！")
    private Long pageNum;

    /**
     * 创建时间开始
     */
    private LocalDateTime createTimeStart;

    /**
     * 创建时间结束
     */
    private LocalDateTime createTimeEnd;

    /**
     * 修改时间开始
     */
    private LocalDateTime updateTimeStart;

    /**
     * 修改时间结束
     */
    private LocalDateTime updateTimeEnd;
}
