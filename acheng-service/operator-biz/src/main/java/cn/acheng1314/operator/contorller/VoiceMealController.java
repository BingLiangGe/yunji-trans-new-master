package cn.acheng1314.operator.contorller;

import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.operator.constant.DiscountTypeEnum;
import cn.acheng1314.operator.dto.*;
import cn.acheng1314.operator.entity.VoiceMeal;
import cn.acheng1314.operator.service.IVoiceMealService;
import cn.acheng1314.operator.vo.VoiceMealRespVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Api("语音包套餐控制器")
@RestController
@RequestMapping("/voiceMeal")
public class VoiceMealController {

    @Autowired
    private IVoiceMealService voiceMealService;

    @ApiOperation(value = "添加语音包套餐")
    @PostMapping("/add")
    public ResponseWrap<VoiceMeal> add(@Validated @RequestBody AddVoiceMealDTO dto) {
        if (!DiscountTypeEnum.NONE.getCode().equals(dto.getDiscountType()) && null == dto.getDiscountDetail()) {
            return ResponseWrap.<VoiceMeal>instance().initHttpCode(HttpStatus.BAD_REQUEST, "优惠详情信息不能为空！");
        }
        return voiceMealService.addMeal(dto);
    }

    @ApiOperation(value = "修改语音包套餐")
    @PostMapping("/edit")
    public ResponseWrap<VoiceMeal> edit(@Validated @RequestBody EditVoiceMealDTO dto) {
        return voiceMealService.editMeal(dto);
    }

    @ApiOperation(value = "删除语音包套餐")
    @PostMapping("/del")
    public ResponseWrap<Void> del(@Validated @RequestBody DelVoiceMealDTO dto) {
        if (CollectionUtils.isEmpty(dto.getMealIds())) {
            return ResponseWrap.<Void>instance().initHttpCode(HttpStatus.BAD_REQUEST, "未选中套餐项，请选中后重试！");
        }
        return voiceMealService.delMeal(dto);
    }

    @ApiOperation(value = "分页查询语音包套餐列表")
    @PostMapping("/page")
    public ResponseWrap<PageVo<VoiceMealRespVO>> page(@Validated @RequestBody VoiceMealPageDTO dto) {
        return voiceMealService.findPage(dto);
    }

    @ApiOperation(value = "根据套餐id查询语音包套餐")
    @GetMapping("/getMealById/{mealId}")
    public ResponseWrap<VoiceMeal> getMealById(@PathVariable("mealId") Long mealId) {
        return ResponseWrap.<VoiceMeal>instance().wrap(voiceMealService.getById(mealId), "查询成功！");
    }

    @ApiOperation(value = "根据套餐id查询语音包套餐列表")
    @PostMapping("/getMealListByIds")
    public ResponseWrap<List<VoiceMeal>> getMealListByIds(@Validated @RequestBody MealIdsDTO dto) {
        return voiceMealService.getMealListByIds(dto.getMealIds());
    }

    @ApiOperation(value = "根据区域id查询语音包套餐列表")
    @GetMapping("/getMealListByRegionId/{regionId}")
    public ResponseWrap<List<VoiceMeal>> getMealListByIds(@PathVariable("regionId") Integer regionId) {
        List<VoiceMeal> list = voiceMealService.getMealListByRegionId(regionId);
        return ResponseWrap.<List<VoiceMeal>>instance().ok(list, "查询成功！");
    }

}
