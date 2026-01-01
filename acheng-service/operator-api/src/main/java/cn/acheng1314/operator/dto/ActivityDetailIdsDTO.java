package cn.acheng1314.operator.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.List;

@Data
@AllArgsConstructor
public class ActivityDetailIdsDTO implements Serializable {
    /**
     * 活动ids
     */
    @NotNull(message = "活动ids不能为空！")
    private List<Long> detailIds;

    public ActivityDetailIdsDTO() {
    }
}
