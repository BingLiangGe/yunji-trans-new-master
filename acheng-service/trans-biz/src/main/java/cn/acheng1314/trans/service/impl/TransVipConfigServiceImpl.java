package cn.acheng1314.trans.service.impl;

import acheng1314.cn.exceptions.BusinessException;
import acheng1314.cn.exceptions.NotVipConfigException;
import acheng1314.cn.exceptions.ValidFailedException;
import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.device.dto.GetDeviceByTagDTO;
import cn.acheng1314.device.entity.CloudManagerComponent;
import cn.acheng1314.device.entity.Device;
import cn.acheng1314.device.feign.RemoteCloudManagerComponentApi;
import cn.acheng1314.device.feign.RemoteDeviceApi;
import cn.acheng1314.region.dto.GetRegionDTO;
import cn.acheng1314.region.feign.RemoteRegionApi;
import cn.acheng1314.trans.cache.ChannelDeviceRegionCache;
import cn.acheng1314.trans.cache.SystemCodeCache;
import cn.acheng1314.trans.dto.TransVipConfigDTO;
import cn.acheng1314.trans.dto.TransVipConfigPageDTO;
import cn.acheng1314.trans.dto.VipConfigAddDTO;
import cn.acheng1314.trans.dto.VipConfigDetailsDTO;
import cn.acheng1314.trans.entity.*;
import cn.acheng1314.trans.enums.DefaultUseStatusEnum;
import cn.acheng1314.trans.enums.TransVipConfigTypeEnum;
import cn.acheng1314.trans.enums.TransVipConfigUserTypeEnum;
import cn.acheng1314.trans.mapper.TransVipConfigMapper;
import cn.acheng1314.trans.mapper.TransVipUserInfoMapper;
import cn.acheng1314.trans.service.ITransVipConfigDetailsService;
import cn.acheng1314.trans.service.ITransVipConfigService;
import cn.acheng1314.trans.service.ITransVipLevelService;
import cn.acheng1314.trans.service.ITransVipPriceService;
import cn.acheng1314.trans.vo.TransUserVipConfigVO;
import cn.acheng1314.trans.vo.TransVipConfigDetailsListVO;
import cn.acheng1314.trans.vo.TransVipConfigVO;
import cn.acheng1314.trans.vo.VipConfigPageVO;
import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.exceptions.ValidateException;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

@Service("transVipConfigService")
public class TransVipConfigServiceImpl extends ServiceImpl<TransVipConfigMapper, TransVipConfig> implements ITransVipConfigService {

    @Autowired
    private SystemCodeCache systemCodeCache;

    @Autowired
    private ChannelDeviceRegionCache channelDeviceRegionCache;

    @Autowired
    private ITransVipConfigDetailsService transVipConfigDetailsService;

    @Autowired
    private ITransVipPriceService transVipPriceService;

    @Autowired
    private ITransVipLevelService transVipLevelService;

    @Autowired
    private RemoteDeviceApi remoteDeviceApi;

    @Autowired
    private RemoteRegionApi remoteRegionApi;

    @Autowired
    private TransVipUserInfoMapper transVipUserInfoMapper;

    @Autowired
    private RemoteCloudManagerComponentApi remoteCloudManagerComponentApi;

    @Override
    public ResponseWrap<PageVo<VipConfigPageVO>> pageList(TransVipConfigPageDTO dto) {
        IPage<VipConfigPageVO> convert = this.page(new Page<>(dto.getPageSize(), dto.getPageNum()),
                Wrappers.<TransVipConfig>lambdaQuery()
                        .like(StringUtils.isNotEmpty(dto.getDeviceTypeId()), TransVipConfig::getDeviceTypeIds, dto.getDeviceTypeId())
                        .like(StringUtils.isNotEmpty(dto.getSystemCode()), TransVipConfig::getServiceCodes, dto.getSystemCode())
                        .eq(Objects.equals(null, dto.getRegionId()), TransVipConfig::getRegionId, dto.getRegionId()))
                .convert(page -> {
                    VipConfigPageVO configPageVO = VipConfigPageVO.builder().id(page.getId()).build();

                    String ids = page.getDeviceTypeIds();
                    List<Object> idArray;
                    if (StringUtils.isNotEmpty(ids)) {
                        idArray = Arrays.asList(ids.split(","));
                        configPageVO.setDeviceTypeName(channelDeviceRegionCache.getDeviceTypeName(idArray));
                    }
                    ids = page.getServiceCodes();
                    if (StringUtils.isNotEmpty(ids)) {
                        idArray = Arrays.asList(ids.split(","));
                        configPageVO.setSystemName(systemCodeCache.getSystemName(idArray));
                    }
                    if (!Objects.equals(null, page.getRegionId())) {
                        configPageVO.setRegionName(channelDeviceRegionCache.getRegionName(page.getRegionId().toString()));
                    }
                    return configPageVO;
                });
        return ResponseWrap.<VipConfigPageVO>instance().coverToPage(convert);
    }


    @Transactional
    @Override
    public void modifyConfig(VipConfigDetailsDTO dto) {

        //更新会员开通价格
        List<TransVipPrice> vipPrices = JSONArray.parseArray(dto.getTransVipPrices(), TransVipPrice.class);
        transVipPriceService.updateBatchById(vipPrices);

        List<TransVipConfigDetails> vipConfigDetails = JSONArray.parseArray(dto.getVipConfigDetails(), TransVipConfigDetails.class);

        List<TransVipConfigDetails> normalVipConfig = JSONArray.parseArray(dto.getNormalConfigDetails(), TransVipConfigDetails.class);

        //更新vip配置关联表
        update(Wrappers.<TransVipConfig>lambdaUpdate()
                .set(TransVipConfig::getRegionId, dto.getRegionId())
                .set(TransVipConfig::getDeviceTypeIds, dto.getDeviceTypeIds())
                .eq(TransVipConfig::getId, dto.getConfigId()));

        //校验参数
        checkParams(dto.getRegionId(), dto.getDeviceTypeIds(), vipPrices, vipConfigDetails, normalVipConfig);

        //更新会员配置
        transVipConfigDetailsService.saveOrUpdateBatch(vipConfigDetails);
        //更新普通会员配置
        transVipConfigDetailsService.saveOrUpdateBatch(normalVipConfig);
    }

    @Override
    public VipConfigDetailsDTO details(Integer id) {
        VipConfigDetailsDTO vipConfigDetailsDTO = new VipConfigDetailsDTO();

        TransVipConfig transVipConfig = getById(id);
        if (transVipConfig == null) {
            throw new BusinessException("配置信息不存在");
        }
        vipConfigDetailsDTO.setRegionId(transVipConfig.getRegionId());
        vipConfigDetailsDTO.setDeviceTypeIds(transVipConfig.getDeviceTypeIds());

        //会员开通价格配置
        List<TransVipPrice> vipPrices = transVipPriceService.list(Wrappers.<TransVipPrice>lambdaQuery()
                .eq(TransVipPrice::getRegionId, transVipConfig.getRegionId())
                .in(TransVipPrice::getDeviceTypeIds, transVipConfig.getDeviceTypeIds())
                .orderByAsc(TransVipPrice::getTime));
        vipConfigDetailsDTO.setTransVipPrices(JSONObject.toJSONString(vipPrices));

        //vip配置信息
        List<TransVipConfigDetails> vipConfigDetails = transVipConfigDetailsService.list(Wrappers.<TransVipConfigDetails>lambdaQuery()
                .eq(TransVipConfigDetails::getVipConfigId, id)
                .eq(TransVipConfigDetails::getDefaultStatus, DefaultUseStatusEnum.FALSE.getStatus())
                .eq(TransVipConfigDetails::getType, TransVipConfigTypeEnum.VIP.name()));
        vipConfigDetailsDTO.setVipConfigDetails(JSONObject.toJSONString(vipConfigDetails));

        //普通用户配置信息
        List<TransVipConfigDetails> normalConfigDetails = transVipConfigDetailsService.list(Wrappers.<TransVipConfigDetails>lambdaQuery()
                .eq(TransVipConfigDetails::getVipConfigId, id)
                .eq(TransVipConfigDetails::getDefaultStatus, DefaultUseStatusEnum.FALSE.getStatus())
                .eq(TransVipConfigDetails::getType, TransVipConfigTypeEnum.NORMAL.name()));
        vipConfigDetailsDTO.setNormalConfigDetails(JSONObject.toJSONString(normalConfigDetails));
        return vipConfigDetailsDTO;
    }

    @Transactional
    @Override
    public void addConfig(VipConfigAddDTO dto) {
        TransVipLevel transVipLevel = transVipLevelService.list().get(0);

        List<TransVipPrice> vipPrices = JSONArray.parseArray(dto.getTransVipPrices(), TransVipPrice.class);
        List<TransVipConfigDetails> vipConfigDetails = JSONArray.parseArray(dto.getVipConfigDetails(), TransVipConfigDetails.class);
        String serviceCodes = vipConfigDetails.stream().map(TransVipConfigDetails::getServiceCode).collect(Collectors.joining(","));
        List<TransVipConfigDetails> normalVipConfig = JSONArray.parseArray(dto.getNormalConfigDetails(), TransVipConfigDetails.class);

        //校验参数
        checkParams(dto.getRegionId(), dto.getDeviceTypeIds(), vipPrices, vipConfigDetails, normalVipConfig);

        TransVipConfig transVipConfig = new TransVipConfig();
        transVipConfig.setVipId(transVipLevel.getId());
        transVipConfig.setDeviceTypeIds(dto.getDeviceTypeIds());
        transVipConfig.setRegionId(dto.getRegionId());
        transVipConfig.setServiceCodes(serviceCodes);
        this.save(transVipConfig);

        //更新会员开通价格
        transVipPriceService.saveBatch(vipPrices);

        //更新会员配置
        vipConfigDetails.forEach(details -> details.setVipConfigId(transVipConfig.getId()));
        transVipConfigDetailsService.saveBatch(vipConfigDetails);

        //更新普通会员配置
        normalVipConfig.forEach(normal -> normal.setVipConfigId(transVipConfig.getId()));
        transVipConfigDetailsService.saveBatch(normalVipConfig);
    }

    @Override
    public List<String> getUsedDeviceType(Integer regionId) {
        List<TransVipConfig> list = list(lambdaQuery().eq(TransVipConfig::getRegionId, regionId));
        if (CollectionUtils.isEmpty(list)) {
            return null;
        }
        List<String> collect = list.stream().map(TransVipConfig::getDeviceTypeIds).collect(Collectors.toList());
        List<String> typeIds = new ArrayList<>();
        collect.forEach(item -> typeIds.addAll(Arrays.asList(item.split(","))));
        return typeIds;
    }

    @Override
    public int getDeviceTransTimes(String deviceTag, String systemCode, TransVipConfigTypeEnum typeEnum) {
        TransVipConfig transVipConfig = getConfigByDeviceTag(deviceTag);
        if (transVipConfig == null) {
            throw new NotVipConfigException("该功能未配置翻译次数");
        }
        TransVipConfigDetails configDetails = transVipConfigDetailsService.getOne(Wrappers.<TransVipConfigDetails>lambdaQuery()
                .eq(TransVipConfigDetails::getVipConfigId, transVipConfig.getId())
                .eq(TransVipConfigDetails::getType, typeEnum.name())
                .eq(TransVipConfigDetails::getServiceCode, systemCode));
        if (configDetails == null) {
            throw new NotVipConfigException("该功能未配置翻译次数");
        }

        return Objects.equals(configDetails.getTimes(), null) ? 0 : configDetails.getTimes();
    }

    @Override
    public TransVipConfigDetails getVipConfigDetail(String deviceTag, String systemCode) {
        TransVipConfig vipConfig = getConfigByDeviceTag(deviceTag);
        if (null == vipConfig) {
            throw new NotVipConfigException("该功能未配置翻译次数");
        }
        return transVipConfigDetailsService.getOne(Wrappers.<TransVipConfigDetails>lambdaQuery()
                .eq(TransVipConfigDetails::getVipConfigId, vipConfig.getId())
                .eq(TransVipConfigDetails::getServiceCode, systemCode));
    }

    @Override
    public IPage<TransVipConfig> getPage(TransVipConfigPageDTO dto) {
        IPage<TransVipConfig> page = page(new Page<>(dto.getPageNum(), dto.getPageSize()),
                Wrappers.<TransVipConfig>lambdaQuery()
                        .eq(StringUtils.isNotEmpty(dto.getRegionId()), TransVipConfig::getRegionId, dto.getRegionId())
                        .apply(StringUtils.isNotEmpty(dto.getDeviceTypeId()), "find_in_set({0}, device_type_ids)", dto.getDeviceTypeId()));
        page.getRecords().stream().forEach(t -> getRegion(t));
        return page;

    }

    @Override
    public void saveOrUpdateDto(TransVipConfigDTO dto) {
        List<TransVipPrice> transVipPrices = new ArrayList<>();
        TransVipConfig transVipConfig = new TransVipConfig();
        BeanUtil.copyProperties(dto, transVipConfig);
        //使用默认金额
        if (dto.isDefaultPrice()) {
            List<TransVipPrice> list = transVipPriceService.list();
            transVipPrices = list.stream().map(t -> setPrice(t, dto)).collect(Collectors.toList());
        } else {
            //不使用默认金额
            List<TransVipPrice> list = new ArrayList<>();
            setPriceV2(list, dto);
        }
        //批量插入会员价格
        transVipPriceService.saveBatch(transVipPrices);

        if (dto.isDefaultUserConfig()) {

        }
        if (dto.isDefaultVipConfig()) {

        }
//        saveOrUpdate();
    }

    @Override
    public List<TransVipConfigDetailsListVO> getVipConfigDetails(String deviceTag) {
        TransVipConfig config = getConfigByDeviceTag(deviceTag);
        if (null == config) {
            throw new ValidFailedException("未找到对应配置，请联系客服");
        }

        Device device = remoteDeviceApi.getDeviceByTag(GetDeviceByTagDTO.builder().deviceTag(deviceTag).build()).getData();
        if (null == device){
            throw new BusinessException("设备号不存在");
        }

        TransVipUserInfo vipUserInfo = transVipUserInfoMapper.selectOne(Wrappers.<TransVipUserInfo>lambdaQuery().eq(TransVipUserInfo::getRegionId, device.getRegionId()));
        String vipType = TransVipConfigTypeEnum.NORMAL.name();
        if (vipUserInfo != null && vipUserInfo.getIsExpire() != 0) {
            vipType = TransVipConfigTypeEnum.VIP.name();
        }
        List<TransVipConfigDetails> list = transVipConfigDetailsService.list(Wrappers.<TransVipConfigDetails>lambdaQuery()
                .eq(TransVipConfigDetails::getVipConfigId, config.getId())
                .eq(TransVipConfigDetails::getType, vipType));
        List<String> collect = list.stream().map(TransVipConfigDetails::getServiceCode).collect(Collectors.toList());
        ResponseWrap<List<CloudManagerComponent>> byRoutTag = remoteCloudManagerComponentApi.getByRoutTag(collect);
        if (null == byRoutTag.getData()) {
            throw new NotVipConfigException("服务不存在");
        }
        return list.stream().map(t -> getServiceInfo(t, byRoutTag.getData())).collect(Collectors.toList());
    }

    @Override
    public TransUserVipConfigVO getUserVipConfig(String deviceTag) {
        TransVipConfig config = getConfigByDeviceTag(deviceTag);
        if (null == config) {
            throw new ValidFailedException("未找到对应配置，请联系客服");
        }

        List<TransVipConfigDetails> details = transVipConfigDetailsService.list(Wrappers.<TransVipConfigDetails>lambdaQuery()
                .eq(TransVipConfigDetails::getVipConfigId, config.getId()));
        if (CollectionUtils.isEmpty(details)){
            throw new ValidFailedException("未找到对应配置，请联系客服");
        }

        List<String> serviceCodes = details.stream().map(TransVipConfigDetails::getServiceCode).collect(Collectors.toList());
        ResponseWrap<List<CloudManagerComponent>> byRoutTag = remoteCloudManagerComponentApi.getByRoutTag(serviceCodes);
        if (null == byRoutTag.getData()) {
            throw new NotVipConfigException("服务不存在");
        }

        //根据用户类型分组
        Map<String, List<TransVipConfigDetailsListVO>> configMap = details.stream().map(t -> getServiceInfo(t, byRoutTag.getData())).collect(Collectors.groupingBy(TransVipConfigDetailsListVO::getType));

        TransUserVipConfigVO transUserVipConfigVO = new TransUserVipConfigVO();
        if (configMap.get(TransVipConfigUserTypeEnum.VIP.name()) != null){
            transUserVipConfigVO.setVipConfigs(configMap.get(TransVipConfigUserTypeEnum.VIP.name()));
        }

        if (configMap.get(TransVipConfigUserTypeEnum.NORMAL.name()) != null){
            transUserVipConfigVO.setNormalConfigs(configMap.get(TransVipConfigUserTypeEnum.NORMAL.name()));
        }

        return transUserVipConfigVO;
    }

    //填充服务信息
    private TransVipConfigDetailsListVO getServiceInfo(TransVipConfigDetails t, List<CloudManagerComponent> routs) {
        TransVipConfigDetailsListVO tVO = new TransVipConfigDetailsListVO();
        BeanUtil.copyProperties(t, tVO);
        for (CloudManagerComponent c : routs) {
            if (t.getServiceCode().equals(c.getRoutTag())) {
                tVO.setServiceName(c.getTitle());
                tVO.setServiceUrl(c.getImgUrl());
            }
        }
        return tVO;
    }

    private List<TransVipPrice> setPriceV2(List<TransVipPrice> t, TransVipConfigDTO dto) {
        if (dto.getOneMonthPrice() != null) {
            TransVipPrice transVipPrice = new TransVipPrice();
            BeanUtil.copyProperties(dto, transVipPrice);
            transVipPrice.setActualAmt(dto.getOneMonthPrice());
            t.add(transVipPrice);
        }
        if (dto.getThreeMonthPrice() != null) {
            TransVipPrice transVipPrice = new TransVipPrice();
            BeanUtil.copyProperties(dto, transVipPrice);
            transVipPrice.setActualAmt(dto.getThreeMonthPrice());
            t.add(transVipPrice);
        }
        if (dto.getSixMonthPrice() != null) {
            TransVipPrice transVipPrice = new TransVipPrice();
            BeanUtil.copyProperties(dto, transVipPrice);
            transVipPrice.setActualAmt(dto.getSixMonthPrice());
            t.add(transVipPrice);
        }
        if (dto.getTwelveMonthPrice() != null) {
            TransVipPrice transVipPrice = new TransVipPrice();
            BeanUtil.copyProperties(dto, transVipPrice);
            transVipPrice.setActualAmt(dto.getTwelveMonthPrice());
            t.add(transVipPrice);
        }
        return t;
    }

    private TransVipPrice setPrice(TransVipPrice t, TransVipConfigDTO dto) {
        if (t.getTime() == 1) {
            dto.setOneMonthPrice(t.getActualAmt());
        }
        if (t.getTime() == 3) {
            dto.setThreeMonthPrice(t.getActualAmt());
        }
        if (t.getTime() == 6) {
            dto.setSixMonthPrice(t.getActualAmt());
        }
        if (t.getTime() == 12) {
            dto.setTwelveMonthPrice(t.getActualAmt());
        }
        t.setRegionId(dto.getRegionId());
        t.setDeviceTypeIds(dto.getVipDeviceTypeIds());
        return t;
    }

    private TransVipConfigVO getRegion(TransVipConfig t) {
        TransVipConfigVO transVipConfigVO = new TransVipConfigVO();
        BeanUtil.copyProperties(t, transVipConfigVO);
        transVipConfigVO.setRegionName(remoteRegionApi.getRegion(GetRegionDTO.builder().regionId(t.getRegionId()).build()).getData().getName());
        return transVipConfigVO;
    }

    private void checkParams(Integer regionId, String deviceTypeIds, List<TransVipPrice> transVipPrices,
                             List<TransVipConfigDetails> transVipConfigDetails, List<TransVipConfigDetails> normalVipConfig) {

        List<TransVipConfig> list = list(lambdaQuery().eq(TransVipConfig::getRegionId, regionId));
        //校验该渠道的设备类型是否已经配置
        if (!CollectionUtils.isEmpty(list)) {
            List<String> collect = list.stream().map(TransVipConfig::getDeviceTypeIds).collect(Collectors.toList());
            List<String> typeIds = new ArrayList<>();
            collect.forEach(item -> typeIds.addAll(Arrays.asList(item.split(","))));

            String[] split = deviceTypeIds.split(",");
            for (String s : split) {
                if (typeIds.contains(s)) {
                    throw new ValidateException("非法操作");
                }
            }
        }
        transVipPrices.forEach(transVipPrice -> checkPrice(transVipPrice.getActualAmt(), "vip开通价格"));

        transVipConfigDetails.forEach(transVipConfig -> checkPrice(transVipConfig.getPrice(), "vip价格"));

        normalVipConfig.forEach(transVipConfig -> checkPrice(transVipConfig.getPrice(), "普通用户价格"));

        transVipConfigDetails.forEach(transVipConfig -> {
            Integer times = transVipConfig.getTimes();
            if ((Objects.equals(null, times) && transVipConfig.getInfiniteStatus() == 0) || times > 8) {
                throw new ValidFailedException("vip次数限制最大8位数");
            }
        });

        normalVipConfig.forEach(normalConfig -> {
            Integer times = normalConfig.getTimes();
            if (Objects.equals(null, times) || times > 8) {
                throw new ValidFailedException("vip次数限制最大8位数");
            }
        });

    }

    /**
     * 校验参数
     *
     * @param price
     * @param message
     */
    private void checkPrice(BigDecimal price, String message) {
        if (null == price) {
            throw new ValidFailedException(String.format("%s不能为空", message));
        }
        BigDecimal bigDecimal = price.setScale(0, BigDecimal.ROUND_DOWN);
        String integer = bigDecimal.toPlainString();
        if (integer.length() > 8) {
            throw new ValidFailedException(String.format("%s不能大于8位数字", message));
        }
    }

    private TransVipConfig getConfigByDeviceTag(String deviceTag) {
        Device device = remoteDeviceApi.getDeviceByTag(GetDeviceByTagDTO.builder().deviceTag(deviceTag).build()).getData();
        return getOne(Wrappers.<TransVipConfig>lambdaQuery()
                .eq(TransVipConfig::getRegionId, device.getRegionId())
                .apply("find_in_set({0}, device_type_ids)", device.getDeviceTypeId()));
    }

}
