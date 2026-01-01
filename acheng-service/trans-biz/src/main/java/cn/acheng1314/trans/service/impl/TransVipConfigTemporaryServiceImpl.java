package cn.acheng1314.trans.service.impl;

import acheng1314.cn.exceptions.ValidFailedException;
import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.trans.cache.ChannelDeviceRegionCache;
import cn.acheng1314.trans.cache.VipConfigCache;
import cn.acheng1314.trans.dto.VipConfigAddDTO;
import cn.acheng1314.trans.dto.VipConfigTemporaryPageDTO;
import cn.acheng1314.trans.entity.*;
import cn.acheng1314.trans.mapper.TransVipConfigTemporaryMapper;
import cn.acheng1314.trans.service.ITransVipConfigDetailsService;
import cn.acheng1314.trans.service.ITransVipConfigTemporaryService;
import cn.acheng1314.trans.service.ITransVipLevelService;
import cn.acheng1314.trans.vo.VipConfigTemporaryVO;
import cn.hutool.core.exceptions.ValidateException;
import com.alibaba.fastjson.JSONArray;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Service("transVipConfigTemporaryService")
public class TransVipConfigTemporaryServiceImpl extends ServiceImpl<TransVipConfigTemporaryMapper, TransVipConfigTemporary> implements ITransVipConfigTemporaryService {

    @Autowired
    private ChannelDeviceRegionCache channelDeviceRegionCache;

    @Autowired
    private ITransVipLevelService transVipLevelService;

    @Autowired
    private ITransVipConfigDetailsService transVipConfigDetailsService;

    @Autowired
    private VipConfigCache vipConfigCache;

    @Override
    public ResponseWrap<PageVo<VipConfigTemporaryVO>> pageList(VipConfigTemporaryPageDTO dto) {
        IPage<VipConfigTemporaryVO> convert = this.page(new Page<>(), Wrappers.<TransVipConfigTemporary>lambdaQuery()
                .in(!Objects.equals(null, dto.getDeviceTypeId()), TransVipConfigTemporary::getDeviceTypeIds, dto.getDeviceTypeId())
                .eq(!Objects.equals(null, dto.getRegionId()), TransVipConfigTemporary::getRegionId, dto.getRegionId()))
                .convert(temporary -> {
                    VipConfigTemporaryVO temporaryVO = new VipConfigTemporaryVO();
                    String[] deviceTypeIds = temporary.getDeviceTypeIds().split(",");
                    String deviceTypeName = channelDeviceRegionCache.getDeviceTypeName(Arrays.asList(deviceTypeIds));
                    temporaryVO.setCreateTime(temporary.getCreateTime());
                    temporaryVO.setDeviceTypeName(deviceTypeName);
                    temporaryVO.setDeviceTypeIds(temporary.getDeviceTypeIds());
                    temporaryVO.setRegionName(channelDeviceRegionCache.getRegionName(temporary.getRegionId().toString()));
                    temporaryVO.setRegionId(temporary.getRegionId().toString());
                    temporaryVO.setStatus(temporary.getStatus());
                    temporaryVO.setId(temporary.getId());
                    return temporaryVO;
                });
        return ResponseWrap.<VipConfigTemporaryVO>instance().coverToPage(convert);
    }

    @Override
    public ResponseWrap<Void> addTemporaryConfig(VipConfigAddDTO dto) {
        TransVipLevel transVipLevel = transVipLevelService.list().get(0);

        List<TransVipConfigDetails> vipConfigDetails = JSONArray.parseArray(dto.getVipConfigDetails(), TransVipConfigDetails.class);
        String serviceCodes = vipConfigDetails.stream().map(TransVipConfigDetails::getServiceCode).collect(Collectors.joining(","));

        TransVipConfigTemporary temporary = new TransVipConfigTemporary();
        temporary.setDeviceTypeIds(dto.getDeviceTypeIds());
        temporary.setRegionId(dto.getRegionId());
        temporary.setServiceCode(serviceCodes);
        temporary.setVipId(transVipLevel.getId());

        this.save(temporary);

        vipConfigDetails.forEach(transVipConfig -> {
            Integer times = transVipConfig.getTimes();
            if ((Objects.equals(null, times) && transVipConfig.getInfiniteStatus() == 0) || times > 8) {
                throw new ValidFailedException("vip次数限制最大8位数");
            }
            transVipConfig.setVipConfigId(temporary.getId());
        });
        transVipConfigDetailsService.saveBatch(vipConfigDetails);

        vipConfigDetails.forEach(transVipConfig -> vipConfigCache.increment(dto.getDeviceTypeIds(), dto.getRegionId(), transVipConfig.getServiceCode(), transVipConfig.getTimes()));
        return ResponseWrap.<Void>instance().ok();
    }

}
