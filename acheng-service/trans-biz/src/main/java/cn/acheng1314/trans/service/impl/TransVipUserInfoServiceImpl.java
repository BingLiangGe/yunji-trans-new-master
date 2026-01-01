package cn.acheng1314.trans.service.impl;

import acheng1314.cn.exceptions.ValidFailedException;
import acheng1314.cn.util.SnowFlake;
import cn.acheng1314.device.dto.CloudManagerMatchUserDTO;
import cn.acheng1314.device.dto.GetDeviceByTagDTO;
import cn.acheng1314.device.entity.Device;
import cn.acheng1314.device.entity.PayInfo;
import cn.acheng1314.device.feign.RemoteCloudManagerDeviceApi;
import cn.acheng1314.device.feign.RemoteDeviceApi;
import cn.acheng1314.trans.cache.VipConfigCache;
import cn.acheng1314.trans.dto.TransVipPayRecordAddDTO;
import cn.acheng1314.trans.entity.*;
import cn.acheng1314.trans.enums.TransVipConfigTypeEnum;
import cn.acheng1314.trans.feign.RemoteTransVipLevelApi;
import cn.acheng1314.trans.mapper.TransVipUserInfoMapper;
import cn.acheng1314.trans.service.*;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.validation.ValidationException;
import java.sql.Wrapper;
import java.time.LocalDateTime;
import java.time.Month;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service("transVipUserInfo")
public class TransVipUserInfoServiceImpl extends ServiceImpl<TransVipUserInfoMapper, TransVipUserInfo> implements ITransVipUserInfoService {

    @Autowired
    private ITransVipPayRecordService transVipPayRecordService;

    @Autowired
    private RemoteDeviceApi remoteDeviceApi;

    @Autowired
    private ITransVipLevelService transVipLevelService;

    @Autowired
    private ITransVipPriceService transVipPriceService;

    @Autowired
    private VipConfigCache vipConfigCache;

    @Autowired
    private ITransVipConfigService transVipConfigService;

    @Autowired
    private ITransVipConfigDetailsService transVipConfigDetailsService;

    @Autowired
    private RemoteCloudManagerDeviceApi remoteCloudManagerDeviceApi;

    @Transactional
    @Override
    public void openVip(PayInfo payInfo) {
        Device device = remoteDeviceApi.getDeviceByTag(GetDeviceByTagDTO.builder().deviceTag(payInfo.getDeviceTag()).build()).getData();
        if (null == device){
            throw new ValidationException("设备不存在");
        }

        TransVipPrice transVipPrice = transVipPriceService.getById(payInfo.getMealId());
        if (null == transVipPrice){
            throw new ValidationException("会员套餐不存在");
        }
        TransVipLevel transVipLevel = transVipLevelService.list().get(0);

        CloudManagerMatchUserDTO userDTO = remoteCloudManagerDeviceApi.getByDevice(device.getTag()).getData();

        if (null == userDTO){
            throw new ValidFailedException("请绑定用户");
        }

        //保存支付记录
        TransVipPayRecordAddDTO recordAddDTO = new TransVipPayRecordAddDTO();
        recordAddDTO.setUserId(userDTO.getUserId());
        recordAddDTO.setPayOrderId(payInfo.getId());
        recordAddDTO.setDeviceTag(payInfo.getDeviceTag());
        recordAddDTO.setRegionId(device.getRegionId());
        recordAddDTO.setDeviceTypeId(device.getDeviceTypeId());
        recordAddDTO.setVipId(transVipLevel.getId());
        recordAddDTO.setPayAmt(payInfo.getPayAmt());
        recordAddDTO.setOriginalAmt(payInfo.getOriginalAmt());
        recordAddDTO.setPayType(payInfo.getPayType());
        recordAddDTO.setStatus(payInfo.getPayStatus());
        recordAddDTO.setDiscountAmt(payInfo.getOriginalAmt().subtract(payInfo.getPayAmt()));
        TransVipPayRecord transVipPayRecord = new TransVipPayRecord();
        transVipPayRecord.setId(SnowFlake.nextId()+"");
        BeanUtils.copyProperties(recordAddDTO, transVipPayRecord);
        TransVipPayRecord payRecord = transVipPayRecordService.getOne(Wrappers.<TransVipPayRecord>lambdaQuery().eq(TransVipPayRecord::getPayOrderId, payInfo.getId()));
        if (null != payRecord){
            transVipPayRecord.setId(payRecord.getId());
        }
        transVipPayRecordService.saveOrUpdate(transVipPayRecord);

        TransVipUserInfo vipUserInfo = this.getOne(Wrappers.<TransVipUserInfo>lambdaQuery()
                .eq(TransVipUserInfo::getUserId, userDTO.getUserId())
                .eq(TransVipUserInfo::getRegionId, device.getRegionId()));
        if (null != vipUserInfo){
            vipUserInfo.setEndTime(vipUserInfo.getEndTime().plus(transVipPrice.getTime(), ChronoUnit.MONTHS));
            this.saveOrUpdate(vipUserInfo);
            return;
        }

        //保存会员信息
        vipUserInfo = new TransVipUserInfo();
        vipUserInfo.setUserId(userDTO.getUserId());
        vipUserInfo.setDeviceTag(device.getTag());
        vipUserInfo.setRegionId(device.getRegionId());
        LocalDateTime now = LocalDateTime.now();
        vipUserInfo.setStartTime(now);
        vipUserInfo.setEndTime(now.plus(transVipPrice.getTime(), ChronoUnit.MONTHS));
        vipUserInfo.setVipId(transVipLevel.getId());
        this.save(vipUserInfo);

        //缓存次数
        TransVipConfig vipConfig = transVipConfigService.getOne(Wrappers.<TransVipConfig>lambdaQuery()
                .eq(TransVipConfig::getRegionId, device.getRegionId())
                .eq(TransVipConfig::getVipId, transVipLevel.getId())
                .apply("find_in_set({0}, device_type_ids)", device.getDeviceTypeId()));
        if (null == vipConfig){
            throw new ValidationException("vip配置信息不存在");
        }

        List<TransVipConfigDetails> transVipConfigDetails = transVipConfigDetailsService.list(Wrappers.<TransVipConfigDetails>lambdaQuery()
                .eq(TransVipConfigDetails::getVipConfigId, vipConfig.getId())
                .eq(TransVipConfigDetails::getType, TransVipConfigTypeEnum.VIP.name()));
        if (CollectionUtils.isEmpty(transVipConfigDetails)){
            throw new ValidationException("vip配置信息不存在");
        }
        Map<String, String> timesMap = transVipConfigDetails.stream().collect(Collectors.toMap(TransVipConfigDetails::getServiceCode, v -> v.getTimes()+""));
        vipConfigCache.putTimes(device.getTag(), timesMap);
    }
}
