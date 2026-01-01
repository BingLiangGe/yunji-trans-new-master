package cn.acheng1314.trans.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.time.LocalDate;

/**
 * 翻译树形反野查询请求包装信息
 *
 * @author songhenan
 */
@Data
@ApiModel("翻译源属性分页查询请求包装信息")
public class TransPropertyPageDTO implements Serializable {

    @ApiModelProperty(required = true, value = "每页条数", example = "15")
    @NotNull(message = "列表查询必须有每页条数！")
    private Long pageSize;

    @ApiModelProperty(required = true, value = "页码", example = "1")
    @NotNull(message = "列表查询必须有页码！")
    private Long pageNum;

    /**
     * 服务名
     */
    @ApiModelProperty(required = true, value = "服务名", example = "TTS")
    private String name;

    /**
     * 翻译通道
     */
    @ApiModelProperty(required = true, value = "翻译渠道", example = "4")
    private Long channelId;

    /**
     * 过期时间
     */
    @ApiModelProperty(required = true, value = "开始过期时间", example = "2020-03-11")
    private LocalDate expiredTimeStart;

    /**
     * 过期时间
     */
    @ApiModelProperty(required = true, value = "结束过期时间", example = "2020-03-11")
    private LocalDate expiredTimeEnd;

    /**
     * 状态
     */
    @ApiModelProperty(required = true, value = "状态", example = "false")
    private Boolean status;

}
