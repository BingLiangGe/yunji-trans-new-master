package cn.acheng1314.device.dto.skydrive;

import lombok.AllArgsConstructor;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.List;

/**
 * 套餐ids
 */
@Data
@AllArgsConstructor
public class MealIdsDTO implements Serializable {
    /**
     * 套餐ids
     */
    @NotNull(message = "套餐ids不能为空！")
    private List<Long> mealIds;

    public MealIdsDTO() {
    }

}
