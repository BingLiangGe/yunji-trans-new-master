package cn.acheng1314.trans.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.io.Serializable;

/**
 * @Title: 指定转写通道
 * @Author: X-TAN
 * @Date: 2020/7/05 18:13
 */
@Data
public class RealTimeTransferTranslatorCacheUpdateDTO implements Serializable {

    @NotBlank(message = "转写通道名称不能为空")
    private String channelCode;
}
