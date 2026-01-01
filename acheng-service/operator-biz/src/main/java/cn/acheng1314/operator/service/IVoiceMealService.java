package cn.acheng1314.operator.service;

import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.operator.dto.*;
import cn.acheng1314.operator.entity.VoiceMeal;
import cn.acheng1314.operator.vo.VoiceMealRespVO;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

public interface IVoiceMealService extends IService<VoiceMeal> {
    ResponseWrap<VoiceMeal> addMeal(AddVoiceMealDTO dto);

    ResponseWrap<VoiceMeal> editMeal(EditVoiceMealDTO dto);

    ResponseWrap<PageVo<VoiceMealRespVO>> findPage(VoiceMealPageDTO dto);

    ResponseWrap<Void> delMeal(DelVoiceMealDTO dto);

    ResponseWrap<List<VoiceMeal>> getMealListByIds(List<Long> mealIds);

    List<VoiceMeal> getMealListByRegionId(Integer regionId);
}
