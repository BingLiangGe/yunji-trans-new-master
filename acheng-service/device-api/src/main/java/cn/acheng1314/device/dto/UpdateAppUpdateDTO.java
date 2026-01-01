package cn.acheng1314.device.dto;

import io.swagger.annotations.ApiModel;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.List;

@Data
@ApiModel("修改app更新请求包装信息")
public class UpdateAppUpdateDTO implements Serializable {

    @NotNull(message = "修改app更新缺少更新id")
    private Long id;

    @NotNull(message = "app名称不能为空")
    private String appName;

    @NotNull(message = "app下载地址不能为空")
    private String url;

    private List<String> tags;

    /**
     * 是否为强制更新
     */
    @NotNull(message = "是否为强制更新")
    private Boolean updateTag;

    private String appVersionName;

    private String remark;


}
