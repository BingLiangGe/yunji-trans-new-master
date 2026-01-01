package cn.acheng1314.operator.service;

import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.operator.dto.*;
import cn.acheng1314.operator.entity.SkydriveMeal;
import cn.acheng1314.operator.vo.SkydriveMealRespVO;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

public interface ISkydriveMealService extends IService<SkydriveMeal> {
    ResponseWrap<SkydriveMeal> addMeal(AddSkydriveMealDTO dto);

    ResponseWrap<SkydriveMeal> editMeal(EditSkydriveMealDTO dto);

    ResponseWrap<PageVo<SkydriveMealRespVO>> findPage(SkydriveMealPageDTO dto);

    ResponseWrap<Void> delMeal(DelSkydriveMealDTO dto);

    ResponseWrap<List<SkydriveMeal>> getMealListByIds(List<Long> mealIds);

    List<SkydriveMeal> getMealListByRegionId(Integer regionId);

    List<SkydriveMeal> getMealListByTypeAndRegion(GetSkydriveMealByTypeDTO dto);
}
