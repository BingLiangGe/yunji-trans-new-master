package cn.acheng1314.operator.service.impl;

import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.device.dto.skydrive.MealIdsDTO;
import cn.acheng1314.device.entity.SkydriveBuyInfo;
import cn.acheng1314.device.feign.RemoteSkydriveApi;
import cn.acheng1314.operator.constant.DiscountTypeEnum;
import cn.acheng1314.operator.dto.*;
import cn.acheng1314.operator.entity.SkydriveMeal;
import cn.acheng1314.operator.mapper.SkydriveMealMapper;
import cn.acheng1314.operator.service.ISkydriveMealService;
import cn.acheng1314.operator.utils.CalcAmountUtils;
import cn.acheng1314.operator.vo.SkydriveMealRespVO;
import cn.acheng1314.region.dto.GetRegionDTO;
import cn.acheng1314.region.dto.RegionListDTO;
import cn.acheng1314.region.entity.Region;
import cn.acheng1314.region.feign.RemoteRegionApi;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.SneakyThrows;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Transactional(rollbackFor = Exception.class)
@Service
public class SkydriveMealServiceImpl extends ServiceImpl<SkydriveMealMapper, SkydriveMeal> implements ISkydriveMealService {

    @Autowired
    private RemoteSkydriveApi remoteSkydriveApi;
    @Autowired
    private RemoteRegionApi remoteRegionApi;

    /**
     * 添加网盘套餐
     *
     * @param dto
     * @return
     */
    @Override
    public ResponseWrap<SkydriveMeal> addMeal(AddSkydriveMealDTO dto) {
        if (DiscountTypeEnum.REDUCE.getCode().equals(dto.getDiscountType())) {
            BigDecimal originalPrice = dto.getOriginalPrice();
            BigDecimal discountDetail = dto.getDiscountDetail();
            if (discountDetail.compareTo(originalPrice) >= 0) {
                return ResponseWrap.<SkydriveMeal>instance().initHttpCode(HttpStatus.BAD_REQUEST, "折扣金额不得大于原价金额！");
            }
        }
        ResponseWrap<Region> regionResponseWrap = remoteRegionApi.getRegion(new GetRegionDTO(dto.getRegionId()));
        if (HttpStatus.OK.value() != regionResponseWrap.getCode()) {
            return ResponseWrap.<SkydriveMeal>instance().initHttpCode(HttpStatus.BAD_REQUEST, "区域信息不存在！");
        }
        SkydriveMeal meal = new SkydriveMeal();
        BeanUtils.copyProperties(dto, meal);
        BigDecimal actualPrice = CalcAmountUtils.calcActualPrice(DiscountTypeEnum.checkCode(dto.getDiscountType()), dto.getOriginalPrice(), dto.getDiscountDetail());
        meal.setActualPrice(actualPrice);
        this.save(meal);
        return ResponseWrap.<SkydriveMeal>instance().wrap(meal, "添加网盘套餐成功！");
    }

    /**
     * 修改网盘套餐
     *
     * @param dto
     * @return
     */
    @Override
    public ResponseWrap<SkydriveMeal> editMeal(EditSkydriveMealDTO dto) {
        SkydriveMeal skydriveMeal = this.getById(dto.getId());
        if (null == skydriveMeal) {
            return ResponseWrap.<SkydriveMeal>instance().initHttpCode(HttpStatus.BAD_REQUEST, "网盘套餐信息不存在！");
        }
        BeanUtils.copyProperties(dto, skydriveMeal);
        this.updateById(skydriveMeal);
        return ResponseWrap.<SkydriveMeal>instance().wrap(skydriveMeal, "修改网盘套餐成功！");
    }

    /**
     * 分页查询网盘套餐列表
     *
     * @param dto
     * @return
     */
    @Override
    public ResponseWrap<PageVo<SkydriveMealRespVO>> findPage(SkydriveMealPageDTO dto) {
        IPage<SkydriveMeal> page = this.page(new Page<>(dto.getPageNum(), dto.getPageSize()), Wrappers.<SkydriveMeal>lambdaQuery()
                .eq(SkydriveMeal::getType, dto.getType())
                .eq(null != dto.getRegionId(), SkydriveMeal::getRegionId, dto.getRegionId())
                .eq(null != dto.getStatus(), SkydriveMeal::getStatus, dto.getStatus())
                .orderByDesc(SkydriveMeal::getCreateTime)
        );
        List<SkydriveMeal> records = page.getRecords();
        if (CollectionUtils.isEmpty(records)) {
            return ResponseWrap.<SkydriveMealRespVO>instance().coverToPage(new Page<>(dto.getPageNum(),dto.getPageSize()), "分页查询网盘套餐列表成功！");
        }
        Map<Integer, Region> regionMap = new HashMap<>();
        List<Integer> regionIds = records.stream().map(SkydriveMeal::getRegionId).distinct().collect(Collectors.toList());
        if (!CollectionUtils.isEmpty(regionIds)) {
            //查询区域名称
            ResponseWrap<List<Region>> responseWrap = remoteRegionApi.list(new RegionListDTO(regionIds));
            if (HttpStatus.OK.value() != responseWrap.getCode()) {
                return ResponseWrap.<PageVo<SkydriveMealRespVO>>instance().initHttpCode(HttpStatus.BAD_REQUEST, "查询区域信息失败！");
            }
            regionMap = responseWrap.getData().stream().collect(Collectors.toMap(Region::getId, region -> region));
        }
        Map<Integer, Region> finalRegionMap = regionMap;
        List<SkydriveMealRespVO> voList = records.stream().map(skydriveMeal -> {
            SkydriveMealRespVO vo = new SkydriveMealRespVO();
            BeanUtils.copyProperties(skydriveMeal, vo);
            String discountType = skydriveMeal.getDiscountType();
            //计算真实金额
            BigDecimal actualPrice = CalcAmountUtils.calcActualPrice(DiscountTypeEnum.checkCode(discountType), skydriveMeal.getOriginalPrice(), skydriveMeal.getDiscountDetail());
            vo.setActualPrice(actualPrice);
            Region region = finalRegionMap.get(skydriveMeal.getRegionId());
            if (null != region) {
                vo.setRegionName(region.getName());
            }
            return vo;
        }).collect(Collectors.toList());
        IPage<SkydriveMealRespVO> result = new Page<>(dto.getPageNum(), dto.getPageSize());
        result.setTotal(page.getTotal());
        result.setRecords(voList);
        return ResponseWrap.<SkydriveMealRespVO>instance().coverToPage(result, "分页查询网盘套餐列表成功！");
    }

    /**
     * 删除网盘套餐信息
     *
     * @param dto
     * @return
     */
    @SneakyThrows
    @Override
    public ResponseWrap<Void> delMeal(DelSkydriveMealDTO dto) {
        //查询网盘套餐id关联的购买记录
        ResponseWrap<List<SkydriveBuyInfo>> responseWrap = remoteSkydriveApi.getBuyInfoByMealIds(new MealIdsDTO(dto.getMealIds()));
        if (HttpStatus.OK.value() != responseWrap.getCode().intValue()) {
            return ResponseWrap.<Void>instance().initHttpCode(HttpStatus.BAD_REQUEST, "查询网盘购买记录失败！");
        }
        List<SkydriveBuyInfo> skydriveBuyInfoList = responseWrap.getData();
        if (!CollectionUtils.isEmpty(skydriveBuyInfoList)) {
            List<Long> collect = skydriveBuyInfoList.stream().map(skydriveBuyInfo -> {
                Long id = skydriveBuyInfo.getId();
                return id;
            }).collect(Collectors.toList());
            return ResponseWrap.<Void>instance().initHttpCode(HttpStatus.BAD_REQUEST, JSONObject.toJSONString(collect) + ",网盘套餐已关联购买记录，暂不能删除！");
        }
        List<Long> mealIds = dto.getMealIds();
        boolean result;
        if (mealIds.size() > 1) {
            result = this.removeByIds(mealIds);
        } else {
            result = this.removeById(mealIds.get(0));
        }
        if (!result) {
            throw new Exception("删除网盘套餐信息错误！");
        }
        return ResponseWrap.<Void>instance().initHttpCode(HttpStatus.OK, "删除网盘套餐信息成功");
    }


    @Override
    public ResponseWrap<List<SkydriveMeal>> getMealListByIds(List<Long> mealIds) {
        List<SkydriveMeal> list = this.list(Wrappers.<SkydriveMeal>lambdaQuery()
                .in(SkydriveMeal::getId, mealIds));
        return ResponseWrap.<List<SkydriveMeal>>instance().wrap(list, "查询网盘套餐列表成功！");
    }

    /**
     * 根据区域id查询网盘套餐信息
     *
     * @param regionId
     * @return
     */
    @Override
    public List<SkydriveMeal> getMealListByRegionId(Integer regionId) {
        return this.list(Wrappers.<SkydriveMeal>lambdaQuery()
                .eq(SkydriveMeal::getRegionId, regionId)
                .eq(SkydriveMeal::getStatus, Boolean.TRUE)
        );
    }

    /**
     * 根据网盘类型和区域id查询网盘套餐列表
     *
     * @param dto
     * @return
     */
    @Override
    public List<SkydriveMeal> getMealListByTypeAndRegion(GetSkydriveMealByTypeDTO dto) {
        return this.list(Wrappers.<SkydriveMeal>lambdaQuery()
                .eq(SkydriveMeal::getRegionId, dto.getRegionId())
                .eq(SkydriveMeal::getType, dto.getType())
                .eq(SkydriveMeal::getStatus, Boolean.TRUE)
        );
    }

}
