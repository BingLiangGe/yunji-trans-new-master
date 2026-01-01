package cn.acheng1314.device.service.impl;

import acheng1314.cn.exceptions.NotFoundException;
import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.device.dto.skydrive.AddSkydriveDTO;
import cn.acheng1314.device.dto.skydrive.SkydriveBuyInfoPageDTO;
import cn.acheng1314.device.entity.SkydriveBuyInfo;
import cn.acheng1314.device.mapper.SkydriveBuyInfoMapper;
import cn.acheng1314.device.service.IDeviceSkydriveBalanceService;
import cn.acheng1314.device.service.ISkydriveBuyInfoService;
import cn.acheng1314.device.vo.ActivityInfo;
import cn.acheng1314.device.vo.SkydriveBuyDetail;
import cn.acheng1314.operator.dto.CouponIdsAndTypeDTO;
import cn.acheng1314.operator.dto.MealIdsDTO;
import cn.acheng1314.operator.entity.SkydriveMeal;
import cn.acheng1314.operator.feign.RemoteActivityApi;
import cn.acheng1314.operator.feign.RemoteSkydriveMealApi;
import cn.acheng1314.operator.vo.CouponDetailVO;
import cn.acheng1314.region.dto.RegionListDTO;
import cn.acheng1314.region.entity.Region;
import cn.acheng1314.region.feign.RemoteRegionApi;
import com.alibaba.fastjson.JSONArray;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.SneakyThrows;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@Transactional(rollbackFor = Exception.class)
public class SkydriveBuyInfoServiceImpl extends ServiceImpl<SkydriveBuyInfoMapper, SkydriveBuyInfo> implements ISkydriveBuyInfoService {

    @Autowired
    private IDeviceSkydriveBalanceService deviceSkydriveBalanceService;
    @Autowired
    private RemoteSkydriveMealApi remoteSkydriveMealApi;
    @Autowired
    private RemoteActivityApi remoteActivityApi;
    @Autowired
    private RemoteRegionApi remoteRegionApi;

    /**
     * 添加网盘购买记录
     *
     * @param dto
     * @return
     */
    @SneakyThrows
    @Override
    public ResponseWrap<SkydriveBuyInfo> addSkydriveBuyInfoAndBalance(AddSkydriveDTO dto) {
        SkydriveBuyInfo info = new SkydriveBuyInfo();
        BeanUtils.copyProperties(dto, info);
        //新增网盘容量
        ResponseWrap<SkydriveMeal> skydriveMealResponseWrap = remoteSkydriveMealApi.getMealById(dto.getSkydriveMealId());
        if (HttpStatus.OK.value() != skydriveMealResponseWrap.getCode().intValue()) {
            return ResponseWrap.<SkydriveBuyInfo>instance().initHttpCode(HttpStatus.BAD_REQUEST, "网盘套餐不存在！");
        }
        SkydriveMeal skydriveMeal = skydriveMealResponseWrap.getData();
        Integer size = skydriveMeal.getSize();
        Integer regionId = skydriveMeal.getRegionId();
        info.setRegionId(regionId);
        info.setSkydriveMealId(skydriveMeal.getId());
        this.save(info);
        deviceSkydriveBalanceService.addBalance(dto.getDeviceTag(), new BigDecimal(size), regionId, dto.getType(), skydriveMeal.getTimeLength());
        return ResponseWrap.<SkydriveBuyInfo>instance().wrap(info, "添加成功");
    }

    /**
     * 添加购买记录
     *
     * @param dto
     * @return
     */
    @SneakyThrows
    @Override
    public SkydriveBuyInfo addBuyInfo(AddSkydriveDTO dto) {
        SkydriveBuyInfo info = new SkydriveBuyInfo();
        BeanUtils.copyProperties(dto, info);
        //新增网盘容量
        ResponseWrap<SkydriveMeal> skydriveMealResponseWrap = remoteSkydriveMealApi.getMealById(dto.getSkydriveMealId());
        if (HttpStatus.OK.value() != skydriveMealResponseWrap.getCode().intValue()) {
            throw new NotFoundException("网盘套餐不存在！");
        }
        SkydriveMeal skydriveMeal = skydriveMealResponseWrap.getData();
        Integer regionId = skydriveMeal.getRegionId();
        info.setRegionId(regionId);
        info.setSkydriveMealId(skydriveMeal.getId());
        this.save(info);
        return info;
    }

    /**
     * 查询网盘购买记录
     *
     * @param dto
     * @return
     */
    @Override
    public ResponseWrap<PageVo<SkydriveBuyDetail>> findPage(SkydriveBuyInfoPageDTO dto) {
        IPage<SkydriveBuyDetail> page = baseMapper.selectSkydriveBuyInfoPage(new Page<>(dto.getPageNum(), dto.getPageSize()), dto);
        List<SkydriveBuyDetail> records = page.getRecords();
        if (CollectionUtils.isEmpty(records)) {
            return ResponseWrap.<SkydriveBuyDetail>instance().coverToPage(new Page<>(dto.getPageNum(), dto.getPageSize()), "分页查询网盘购买记录成功！");
        }
        List<Long> mealIds = records.stream().map(SkydriveBuyDetail::getSkydriveMealId).distinct().collect(Collectors.toList());
        Map<Long, SkydriveMeal> skydriveMealMap = new HashMap<>();
        if (!CollectionUtils.isEmpty(mealIds)) {
            //查询网盘套餐
            ResponseWrap<List<SkydriveMeal>> skydriveMealResp = remoteSkydriveMealApi.getMealListByIds(new MealIdsDTO(mealIds));
            if (HttpStatus.OK.value() != skydriveMealResp.getCode()) {
                return ResponseWrap.<PageVo<SkydriveBuyDetail>>instance().initHttpCode(HttpStatus.BAD_REQUEST, "查询网盘套餐信息失败！");
            }
            List<SkydriveMeal> skydriveMealList = skydriveMealResp.getData();
            if (!CollectionUtils.isEmpty(skydriveMealList)) {
                skydriveMealMap = skydriveMealList.stream().collect(Collectors.toMap(SkydriveMeal::getId, skydriveMeal -> skydriveMeal));
            }
        }
        //获取活动id
        List<String> couponIds = records.stream().filter(skydriveBuyDetail -> StringUtils.isNotBlank(skydriveBuyDetail.getActivityIds())).map(SkydriveBuyDetail::getActivityIds).distinct().collect(Collectors.toList());
        List<Long> couponIdList = new ArrayList<>();
        if (!CollectionUtils.isEmpty(couponIds)) {
            for (String str : couponIds) {
                List list = JSONArray.parseObject(str, List.class);
                for (Object couponId : list) {
                    couponIdList.add(Long.valueOf(couponId.toString()));
                }
            }
            couponIdList = couponIdList.stream().distinct().collect(Collectors.toList());
        }
        Map<Long, CouponDetailVO> detailListMap = new HashMap<>();
        if (!CollectionUtils.isEmpty(couponIdList)) {
            //查询活动信息
            CouponIdsAndTypeDTO couponIdsAndTypeDTO = new CouponIdsAndTypeDTO();
            couponIdsAndTypeDTO.setCouponIds(couponIdList);
            couponIdsAndTypeDTO.setCouponType(dto.getType());
            ResponseWrap<List<CouponDetailVO>> detailListByIdsResp = remoteActivityApi.getCouponListByIdsAndType(couponIdsAndTypeDTO);
            if (HttpStatus.OK.value() != detailListByIdsResp.getCode()) {
                return ResponseWrap.<PageVo<SkydriveBuyDetail>>instance().initHttpCode(HttpStatus.BAD_REQUEST, "查询活动信息失败！");
            }
            if (!CollectionUtils.isEmpty(detailListByIdsResp.getData())) {
                detailListMap = detailListByIdsResp.getData().stream().collect(Collectors.toMap(CouponDetailVO::getCouponId, detaiInfoVO -> detaiInfoVO));
            }
        }
        Map<Integer, Region> regionMap = new HashMap<>();
        List<Integer> regionIds = records.stream().map(SkydriveBuyDetail::getRegionId).distinct().collect(Collectors.toList());
        if (!CollectionUtils.isEmpty(regionIds)) {
            //查询区域名称
            ResponseWrap<List<Region>> responseWrap = remoteRegionApi.list(new RegionListDTO(regionIds));
            if (responseWrap.getCode() != HttpStatus.OK.value()) {
                return ResponseWrap.<PageVo<SkydriveBuyDetail>>instance().initHttpCode(HttpStatus.BAD_REQUEST, "查询区域信息失败！");
            }
            if (!CollectionUtils.isEmpty(responseWrap.getData())) {
                regionMap = responseWrap.getData().stream().collect(Collectors.toMap(Region::getId, region -> region));
            }
        }
        Map<Integer, Region> finalRegionMap = regionMap;
        Map<Long, SkydriveMeal> finalSkydriveMealMap = skydriveMealMap;
        Map<Long, CouponDetailVO> finalDetailListMap = detailListMap;
        records.forEach(detail -> {
            SkydriveMeal skydriveMeal = finalSkydriveMealMap.get(detail.getSkydriveMealId());
            if (null != skydriveMeal) {
                detail.setSize(skydriveMeal.getSize());
                detail.setOriginalPrice(skydriveMeal.getOriginalPrice());
                detail.setTimeLength(skydriveMeal.getTimeLength());
                detail.setMealActualPrice(skydriveMeal.getActualPrice());
                detail.setMealDiscountType(skydriveMeal.getDiscountType());
                detail.setMealDiscountDetail(skydriveMeal.getDiscountDetail());
            }
            String couponIdStr = detail.getActivityIds();
            if (StringUtils.isNotBlank(couponIdStr)) {
                List<ActivityInfo> infoList = new ArrayList<>();
                List couponIdLists = JSONArray.parseObject(couponIdStr, List.class);
                for (Object couponId : couponIdLists) {
                    CouponDetailVO detaiInfoVO = finalDetailListMap.get(Long.valueOf(couponId.toString()));
                    if (null != detaiInfoVO) {
                        ActivityInfo activityInfo = new ActivityInfo();
                        activityInfo.setDiscountType(detaiInfoVO.getDiscountType());
                        activityInfo.setDiscountDetail(detaiInfoVO.getDiscountDetail());
                        infoList.add(activityInfo);
                    }
                }
                detail.setActivityInfoList(infoList);
            }
            Region region = finalRegionMap.get(detail.getRegionId());
            if (null != region) {
                detail.setRegionName(region.getName());
            }
        });
        return ResponseWrap.<SkydriveBuyDetail>instance().coverToPage(page, "分页查询网盘列表成功！");
    }

    /**
     * 根据套餐id查询网盘购买记录
     *
     * @return
     */
    @Override
    public ResponseWrap<List<SkydriveBuyInfo>> getBuyInfoByMealIds(List<Long> mealIds) {
        List<SkydriveBuyInfo> skydriveBuyInfoList = this.list(Wrappers.<SkydriveBuyInfo>lambdaQuery()
                .in(SkydriveBuyInfo::getSkydriveMealId, mealIds));
        if (CollectionUtils.isEmpty(skydriveBuyInfoList)) {
            return ResponseWrap.<List<SkydriveBuyInfo>>instance().ok(skydriveBuyInfoList, "查询成功！");
        }
        return ResponseWrap.<List<SkydriveBuyInfo>>instance().wrap(skydriveBuyInfoList, "查询成功！");
    }

    /**
     * 根据支付订单id查询购买记录
     *
     * @param payOrderId
     * @return
     */
    @Override
    public SkydriveBuyInfo queryBuyInfoByPayOrderId(Long payOrderId) {
        return this.getOne(Wrappers.<SkydriveBuyInfo>lambdaQuery()
                .eq(SkydriveBuyInfo::getPayOrderId, payOrderId)
        );
    }

}
