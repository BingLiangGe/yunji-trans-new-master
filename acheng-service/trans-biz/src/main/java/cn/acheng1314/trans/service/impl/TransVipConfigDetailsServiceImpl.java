package cn.acheng1314.trans.service.impl;

import acheng1314.cn.exceptions.BusinessException;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.device.dto.GetDeviceByTagDTO;
import cn.acheng1314.device.entity.Device;
import cn.acheng1314.device.feign.RemoteDeviceApi;
import cn.acheng1314.trans.dto.TransVipConfigDetailsDTO;
import cn.acheng1314.trans.entity.TransVipConfig;
import cn.acheng1314.trans.entity.TransVipConfigDetails;
import cn.acheng1314.trans.enums.TransVipConfigUserTypeEnum;
import cn.acheng1314.trans.mapper.TransVipConfigDetailsMapper;
import cn.acheng1314.trans.service.ITransVipConfigDetailsService;
import cn.acheng1314.trans.vo.TransVipConfigDetailsVO;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service("transVipConfigDetailsService")
public class TransVipConfigDetailsServiceImpl extends ServiceImpl<TransVipConfigDetailsMapper, TransVipConfigDetails> implements ITransVipConfigDetailsService {
    @Autowired
    private RemoteDeviceApi remoteDeviceApi;

    @Autowired
    private TransVipConfigServiceImpl transVipConfigService;
    @Override

    public TransVipConfigDetailsVO TransVipConfigDetails(TransVipConfigDetailsDTO dto) {
        //获取设备型号
        ResponseWrap<Device> deviceByTag = remoteDeviceApi.getDeviceByTag(GetDeviceByTagDTO.builder().deviceTag(dto.getTag()).build());
        if (null == deviceByTag.getData())
            throw new BusinessException(deviceByTag.getMsg());
        TransVipConfig one = transVipConfigService.getOne(Wrappers.<TransVipConfig>lambdaQuery()
                .eq(TransVipConfig::getRegionId, deviceByTag.getData().getRegionId())
                .apply("find_in_set({0}, device_type_ids)", deviceByTag.getData().getDeviceTypeId()));

        List<TransVipConfigDetails> list = this.list(Wrappers.<TransVipConfigDetails>lambdaQuery()
                .eq(TransVipConfigDetails::getVipConfigId, one.getId()));

        TransVipConfigDetailsVO transVipConfigDetailsVO = new TransVipConfigDetailsVO();
        //普通会员服务
        List<TransVipConfigDetails> normal = list.stream()
                .filter(t -> t.getType().equals(TransVipConfigUserTypeEnum.NORMAL.name())).collect(Collectors.toList());
        //vip服务
        List<TransVipConfigDetails> vip = list.stream()
                .filter(t -> t.getType().equals(TransVipConfigUserTypeEnum.VIP.name())).collect(Collectors.toList());

        transVipConfigDetailsVO.setUserService(normal);
        transVipConfigDetailsVO.setVipService(vip);
        return transVipConfigDetailsVO;
    }
}
