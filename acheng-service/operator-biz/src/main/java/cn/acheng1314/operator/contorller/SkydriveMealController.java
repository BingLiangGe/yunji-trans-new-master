package cn.acheng1314.operator.contorller;

import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.operator.constant.DiscountTypeEnum;
import cn.acheng1314.operator.dto.*;
import cn.acheng1314.operator.entity.SkydriveMeal;
import cn.acheng1314.operator.service.ISkydriveMealService;
import cn.acheng1314.operator.vo.SkydriveMealRespVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Api("网盘套餐控制器")
@RestController
@RequestMapping("/skydriveMeal")
public class SkydriveMealController {

    @Autowired
    private ISkydriveMealService skydriveMealService;

    @ApiOperation(value = "添加网盘套餐")
    @PostMapping("/add")
    public ResponseWrap<SkydriveMeal> add(@Validated @RequestBody AddSkydriveMealDTO dto) {
        if (!DiscountTypeEnum.NONE.getCode().equals(dto.getDiscountType()) && null == dto.getDiscountDetail()) {
            return ResponseWrap.<SkydriveMeal>instance().initHttpCode(HttpStatus.BAD_REQUEST, "优惠详情信息不能为空！");
        }
        return skydriveMealService.addMeal(dto);
    }

    @ApiOperation(value = "修改网盘套餐")
    @PostMapping("/edit")
    public ResponseWrap<SkydriveMeal> edit(@Validated @RequestBody EditSkydriveMealDTO dto) {
        return skydriveMealService.editMeal(dto);
    }

    @ApiOperation(value = "删除网盘套餐")
    @PostMapping("/del")
    public ResponseWrap<Void> del(@Validated @RequestBody DelSkydriveMealDTO dto) {
        if (CollectionUtils.isEmpty(dto.getMealIds())) {
            return ResponseWrap.<Void>instance().initHttpCode(HttpStatus.BAD_REQUEST, "未选中套餐项，请选中后重试！");
        }
        return skydriveMealService.delMeal(dto);
    }

    @ApiOperation(value = "分页查询网盘套餐列表")
    @PostMapping("/page")
    public ResponseWrap<PageVo<SkydriveMealRespVO>> page(@Validated @RequestBody SkydriveMealPageDTO dto) {
        return skydriveMealService.findPage(dto);
    }

    @ApiOperation(value = "根据套餐id查询网盘套餐")
    @GetMapping("/getMealById/{mealId}")
    public ResponseWrap<SkydriveMeal> getMealById(@PathVariable("mealId") Long mealId) {
        return ResponseWrap.<SkydriveMeal>instance().wrap(skydriveMealService.getById(mealId), "查询成功！");
    }

    @ApiOperation(value = "根据套餐id查询网盘套餐列表")
    @PostMapping("/getMealListByIds")
    public ResponseWrap<List<SkydriveMeal>> getMealListByIds(@Validated @RequestBody MealIdsDTO dto) {
        return skydriveMealService.getMealListByIds(dto.getMealIds());
    }

    @ApiOperation(value = "根据区域id查询网盘套餐列表")
    @GetMapping("/getMealListByRegionId/{regionId}")
    public ResponseWrap<List<SkydriveMeal>> getMealListByRegionId(@PathVariable("regionId") Integer regionId) {
        List<SkydriveMeal> list = skydriveMealService.getMealListByRegionId(regionId);
        return ResponseWrap.<List<SkydriveMeal>>instance().ok(list, "查询成功！");
    }

    @ApiOperation(value = "根据网盘类型和区域id查询网盘套餐列表")
    @PostMapping("/getMealListByTypeAndRegion")
    public ResponseWrap<List<SkydriveMeal>> getMealListByTypeAndRegion(@Validated @RequestBody GetSkydriveMealByTypeDTO dto) {
        List<SkydriveMeal> list = skydriveMealService.getMealListByTypeAndRegion(dto);
        return ResponseWrap.<List<SkydriveMeal>>instance().ok(list, "查询成功！");
    }

}
