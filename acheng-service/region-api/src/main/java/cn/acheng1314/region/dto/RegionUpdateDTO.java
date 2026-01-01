package cn.acheng1314.region.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.List;

@Data
public class RegionUpdateDTO implements Serializable {

    @NotNull(message = "id不能为空")
    private Integer id;

    /**
     * 翻译通道id列表
     */
    private List<Integer> channelIds;
}
