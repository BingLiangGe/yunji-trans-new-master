package cn.acheng1314.operator.service.impl;

import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.device.dto.skydrive.MealIdsDTO;
import cn.acheng1314.device.entity.VoiceBuyInfo;
import cn.acheng1314.device.feign.RemoteVoiceApi;
import cn.acheng1314.operator.constant.DiscountTypeEnum;
import cn.acheng1314.operator.dto.AddVoiceMealDTO;
import cn.acheng1314.operator.dto.DelVoiceMealDTO;
import cn.acheng1314.operator.dto.EditVoiceMealDTO;
import cn.acheng1314.operator.dto.VoiceMealPageDTO;
import cn.acheng1314.operator.entity.VoiceMeal;
import cn.acheng1314.operator.mapper.VoiceMealMapper;
import cn.acheng1314.operator.service.IVoiceMealService;
import cn.acheng1314.operator.utils.CalcAmountUtils;
import cn.acheng1314.operator.vo.VoiceMealRespVO;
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
public class VoiceMealServiceImpl extends ServiceImpl<VoiceMealMapper, VoiceMeal> implements IVoiceMealService {

    @Autowired
    private RemoteVoiceApi remoteVoiceApi;
    @Autowired
    private RemoteRegionApi remoteRegionApi;

    /**
     * 添加语音包
     *
     * @param dto
     * @return
     */
    @Override
    public ResponseWrap<VoiceMeal> addMeal(AddVoiceMealDTO dto) {
        if (DiscountTypeEnum.REDUCE.getCode().equals(dto.getDiscountType())) {
            BigDecimal originalPrice = dto.getOriginalPrice();
            BigDecimal discountDetail = dto.getDiscountDetail();
            if (discountDetail.compareTo(originalPrice) >= 0) {
                return ResponseWrap.<VoiceMeal>instance().initHttpCode(HttpStatus.BAD_REQUEST, "折扣金额不得大于原价金额！");
            }
        }
        ResponseWrap<Region> regionResponseWrap = remoteRegionApi.getRegion(new GetRegionDTO(dto.getRegionId()));
        if (HttpStatus.OK.value() != regionResponseWrap.getCode()) {
            return ResponseWrap.<VoiceMeal>instance().initHttpCode(HttpStatus.BAD_REQUEST, "区域信息不存在！");
        }
        VoiceMeal meal = new VoiceMeal();
        BeanUtils.copyProperties(dto, meal);
        meal.setTime(dto.getTime());
        BigDecimal actualPrice = CalcAmountUtils.calcActualPrice(DiscountTypeEnum.checkCode(dto.getDiscountType()), dto.getOriginalPrice(), dto.getDiscountDetail());
        meal.setActualPrice(actualPrice);
        this.save(meal);
        return ResponseWrap.<VoiceMeal>instance().wrap(meal, "添加语音包套餐成功！");
    }

    /**
     * 修改语音包
     *
     * @param dto
     * @return
     */
    @Override
    public ResponseWrap<VoiceMeal> editMeal(EditVoiceMealDTO dto) {
        VoiceMeal voiceMeal = this.getById(dto.getId());
        if (null == voiceMeal) {
            return ResponseWrap.<VoiceMeal>instance().initHttpCode(HttpStatus.BAD_REQUEST, "语音包套餐信息不存在！");
        }
        BeanUtils.copyProperties(dto, voiceMeal);
        this.updateById(voiceMeal);
        return ResponseWrap.<VoiceMeal>instance().wrap(voiceMeal, "修改语音包套餐成功！");
    }

    /**
     * 分页查询语音包套餐列表
     *
     * @param dto
     * @return
     */
    @Override
    public ResponseWrap<PageVo<VoiceMealRespVO>> findPage(VoiceMealPageDTO dto) {
        IPage<VoiceMeal> page = this.page(new Page<>(dto.getPageNum(), dto.getPageSize()), Wrappers.<VoiceMeal>lambdaQuery()
                .eq(null != dto.getRegionId(), VoiceMeal::getRegionId, dto.getRegionId())
                .eq(null != dto.getStatus(), VoiceMeal::getStatus, dto.getStatus())
                .orderByDesc(VoiceMeal::getCreateTime)
        );
        List<VoiceMeal> records = page.getRecords();
        if (CollectionUtils.isEmpty(records)) {
            return ResponseWrap.<VoiceMealRespVO>instance().coverToPage(new Page<VoiceMealRespVO>(dto.getPageNum(), dto.getPageSize()), "分页查询语音包套餐列表成功！");
        }
        Map<Integer, Region> regionMap = new HashMap<>();
        List<Integer> regionIds = records.stream().map(VoiceMeal::getRegionId).distinct().collect(Collectors.toList());
        if (!CollectionUtils.isEmpty(regionIds)) {
            //查询区域名称
            ResponseWrap<List<Region>> responseWrap = remoteRegionApi.list(new RegionListDTO(regionIds));
            if (HttpStatus.OK.value() != responseWrap.getCode().intValue()) {
                return ResponseWrap.<PageVo<VoiceMealRespVO>>instance().initHttpCode(HttpStatus.BAD_REQUEST, "查询区域信息失败！");
            }
            regionMap = responseWrap.getData().stream().collect(Collectors.toMap(Region::getId, region -> region));
        }
        Map<Integer, Region> finalRegionMap = regionMap;
        List<VoiceMealRespVO> voList = records.stream().map(voiceMeal -> {
            VoiceMealRespVO vo = new VoiceMealRespVO();
            BeanUtils.copyProperties(voiceMeal, vo);
            String discountType = voiceMeal.getDiscountType();
            vo.setTime(voiceMeal.getTime());
            //计算真实金额
            BigDecimal actualPrice = CalcAmountUtils.calcActualPrice(DiscountTypeEnum.checkCode(discountType), voiceMeal.getOriginalPrice(), voiceMeal.getDiscountDetail());
            vo.setActualPrice(actualPrice);
            Region region = finalRegionMap.get(voiceMeal.getRegionId());
            if (null != region) {
                vo.setRegionName(region.getName());
            }
            return vo;
        }).collect(Collectors.toList());
        IPage<VoiceMealRespVO> result = new Page<>(dto.getPageNum(), dto.getPageSize());
        result.setTotal(page.getTotal());
        result.setRecords(voList);
        return ResponseWrap.<VoiceMealRespVO>instance().coverToPage(result, "分页查询语音包套餐列表成功！");
    }

    /**
     * 删除语音包套餐
     *
     * @param dto
     * @return
     */
    @SneakyThrows
    @Override
    public ResponseWrap<Void> delMeal(DelVoiceMealDTO dto) {
        //查询语音包id关联的购买记录
        ResponseWrap<List<VoiceBuyInfo>> responseWrap = remoteVoiceApi.getBuyInfoByMealIds(new MealIdsDTO(dto.getMealIds()));
        if (HttpStatus.OK.value() != responseWrap.getCode().intValue()) {
            return ResponseWrap.<Void>instance().initHttpCode(HttpStatus.BAD_REQUEST, "查询语音包购买记录失败！");
        }
        List<VoiceBuyInfo> voiceBuyInfoList = responseWrap.getData();
        if (!CollectionUtils.isEmpty(voiceBuyInfoList)) {
            List<Long> collect = voiceBuyInfoList.stream().map(voiceBuyInfo -> {
                Long id = voiceBuyInfo.getId();
                return id;
            }).collect(Collectors.toList());
            return ResponseWrap.<Void>instance().initHttpCode(HttpStatus.BAD_REQUEST, JSONObject.toJSONString(collect) + ",语音包已关联购买记录，暂不能删除！");
        }
        List<Long> mealIds = dto.getMealIds();
        boolean result;
        if (mealIds.size() > 1) {
            result = this.removeByIds(mealIds);
        } else {
            result = this.removeById(mealIds.get(0));
        }
        if (!result) {
            throw new Exception("删除语音包套餐信息错误！");
        }
        return ResponseWrap.<Void>instance().initHttpCode(HttpStatus.OK, "删除语音包套餐信息成功");
    }

    /**
     * 根据套餐ids查询语音包列表
     *
     * @param mealIds
     * @return
     */
    @Override
    public ResponseWrap<List<VoiceMeal>> getMealListByIds(List<Long> mealIds) {
        List<VoiceMeal> list = this.list(Wrappers.<VoiceMeal>lambdaQuery()
                .in(VoiceMeal::getId, mealIds));
        return ResponseWrap.<List<VoiceMeal>>instance().wrap(list, "查询语音包套餐列表成功！");
    }

    /**
     * 根据区域id查询网盘套餐信息
     *
     * @param regionId
     * @return
     */
    @Override
    public List<VoiceMeal> getMealListByRegionId(Integer regionId) {
        return this.list(Wrappers.<VoiceMeal>lambdaQuery()
                .eq(VoiceMeal::getRegionId, regionId)
                .eq(VoiceMeal::getStatus, Boolean.TRUE)
        );
    }


}
