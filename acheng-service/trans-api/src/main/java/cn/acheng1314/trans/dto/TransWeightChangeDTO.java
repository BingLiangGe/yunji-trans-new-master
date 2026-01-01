package cn.acheng1314.trans.dto;

import lombok.Getter;
import lombok.Setter;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * @Title:
 * @Author: X-TAN
 * @Date: 2020/5/7 20:33
 * @Version: 1.0
 */
@Getter
@Setter
public class TransWeightChangeDTO {
    /**
     * 服务名
     */
    @NotBlank(message = "transType不能为空")
    private String transType;

    /**
     * 权重列表
     */
    @NotNull(message = "weights不能为空")
    private List<WeightListItem> weights;


    @Setter
    @Getter
    public static class WeightListItem {
        private Integer channelId;
        private Integer weight;
    }
}
