package cn.acheng1314.trans.dto;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.time.LocalDateTime;


/**
 * 翻译记录表-asr
 */

@Data
@ApiModel("asr翻译日志")
public class TransAsrLogDTO implements Serializable {

    @ApiModelProperty(required = true, value = "创建为uuid", example = "abcdasadfasdf")
    @NotNull(message = "id不能为空，必须唯一")
    private String id;

    /**
     * 设备Id
     */
    @ApiModelProperty(required = true, value = "设备id", example = "012345abc")
    @NotNull(message = "设备不能为空")
    private String deviceId;
    /**
     * ip
     */
    @ApiModelProperty(required = true, value = "ip地址", example = "192.168.1.111")
    @NotNull(message = "ip地址不能为空")
    private String ip;

    /**
     * 源语言ID
     */
    @ApiModelProperty(required = true, value = "源语言id", example = "26")
    @NotNull(message = "语言id不能为空")
    private Long fromId;

    /**
     * 目标语言id
     */
    @ApiModelProperty(required = true, value = "目标语言", example = "122")
    private Long toId;

    /**
     * 翻译内容
     */
    @ApiModelProperty(required = true, value = "内容", example = "abcex==")
    @NotNull(message = "内容不能为空")
    private String content;

    /**
     * 翻译内容
     */
    @ApiModelProperty(required = true, value = "内容", example = "abcex==")
    @NotNull(message = "结果不能为空")
    private String result;

    /**
     * 翻译渠道ID，翻译源列表的自增ID
     */
    @ApiModelProperty(required = true, value = "翻译渠道id", example = "1")
    @NotNull(message = "翻译渠道不能为空")
    private Long channelId;

    /**
     * 区域
     */
    @ApiModelProperty(required = true, value = "区域", example = "cn")
    @NotNull(message = "区域不能为空")
    private String region;

    @ApiModelProperty(required = false, value = "状态", example = "1")
    private Integer status;

    @ApiModelProperty(required = true, value = "耗时", example = "123")
    @NotNull(message = "耗时不能为空")
    private Long time;

    @ApiModelProperty(required = false, value = "备注", example = "备注")
    private String remark;

    @ApiModelProperty(required = false, value = "创建时间", example = "2020-03-11 22:53:23")
    private LocalDateTime createTime;

    @ApiModelProperty(required = false, value = "更新时间", example = "2020-03-11 22:53:23")
    private LocalDateTime updateTime;

}
