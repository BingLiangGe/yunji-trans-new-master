package cn.acheng1314.trans.cache;

import acheng1314.cn.exceptions.CantUseVipException;
import acheng1314.cn.exceptions.NotEnoughBalanceException;
import acheng1314.cn.exceptions.NotVipConfigException;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.device.dto.CloudManagerDeviceQueryDTO;
import cn.acheng1314.device.dto.CloudManagerMatchUserDTO;
import cn.acheng1314.device.dto.GetDeviceByTagDTO;
import cn.acheng1314.device.entity.Device;
import cn.acheng1314.device.feign.RemoteCloudManagerDeviceApi;
import cn.acheng1314.device.feign.RemoteDeviceApi;
import cn.acheng1314.trans.entity.TransVipConfigDetails;
import cn.acheng1314.trans.entity.TransVipUserInfo;
import cn.acheng1314.trans.enums.TransVipConfigTypeEnum;
import cn.acheng1314.trans.mapper.TransVipConfigDetailsMapper;
import cn.acheng1314.trans.mapper.TransVipUserInfoMapper;
import cn.acheng1314.trans.service.ITransVipConfigService;
import cn.acheng1314.trans.translation.common.constants.RedisPrefixKey;
import cn.acheng1314.user.feign.RemoteUserWalletInfoApi;
import cn.acheng1314.user.vo.UserWalletInfoVO;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

@Component
public class VipConfigCache {

    @Autowired
    private RedisTemplate<String, String> redisTemplate;

    @Autowired
    private TransVipUserInfoMapper transVipUserInfoMapper;

    @Autowired
    private ITransVipConfigService transVipConfigService;

    @Autowired
    private RemoteDeviceApi remoteDeviceApi;

    @Autowired
    private RemoteUserWalletInfoApi remoteUserWalletInfoApi;

    @Autowired
    private RemoteCloudManagerDeviceApi remoteCloudManagerDeviceApi;


    public boolean checkTimes(String deviceTag, String systemCode) {
        TransVipConfigDetails configDetails = transVipConfigService.getVipConfigDetail(deviceTag, systemCode);

        if (null == configDetails){
            throw new NotVipConfigException();
        }
        boolean isVipService = configDetails.getUseType().equals("VIP");
        TransVipUserInfo vipUserInfo = transVipUserInfoMapper.selectOne(Wrappers.<TransVipUserInfo>lambdaQuery().eq(TransVipUserInfo::getDeviceTag, deviceTag));

        //判断会员是否无限次使用
        if (null != vipUserInfo && isVipService && configDetails.getInfiniteStatus() == 1) {
            return true;
        }

        Integer result = (Integer) Optional.ofNullable(redisTemplate.opsForHash().get(RedisPrefixKey.vipTransTimesKey(deviceTag), systemCode)).orElseGet(() -> {
            int times = 0;
            if (vipUserInfo == null) {
                //普通用户调用次数
                times += transVipConfigService.getDeviceTransTimes(deviceTag, systemCode, TransVipConfigTypeEnum.NORMAL);
            } else {
                //会员调用次数
                times += transVipConfigService.getDeviceTransTimes(deviceTag, systemCode, TransVipConfigTypeEnum.VIP);
            }
            //临时调用次数
            times += transVipConfigService.getDeviceTransTimes(deviceTag, systemCode, TransVipConfigTypeEnum.TEMPORARY);

            redisTemplate.opsForHash().put(RedisPrefixKey.vipTransTimesKey(deviceTag), systemCode, times);
            return times;
        });
        //次数够用，直接返回
        if (result > 0) {
            return true;
        }

        //是否为vip服务
        if (isVipService && vipUserInfo == null) {
            throw new CantUseVipException();
        }

        CloudManagerMatchUserDTO userDTO = remoteCloudManagerDeviceApi.getByDevice(deviceTag).getData();

        UserWalletInfoVO walletInfoVO = remoteUserWalletInfoApi.getWalletByUserId(userDTO.getUserId()).getData();

        if (walletInfoVO.getBalance().compareTo(configDetails.getPrice()) < 0) {
            throw new NotEnoughBalanceException();
        }

        return true;
    }

    public void increment(String deviceTag, String systemCode, int num) {
        redisTemplate.opsForHash().increment(RedisPrefixKey.vipTransTimesKey(deviceTag), systemCode, num);
    }

    public void putTimes(String deviceTag, Map<String, String> kv) {
        redisTemplate.opsForHash().putAll(RedisPrefixKey.vipTransTimesKey(deviceTag), kv);
    }

    @Async
    public void increment(String deviceTypes, Integer regionId, String systemCode, int num) {
        Set<String> keys = redisTemplate.keys(RedisPrefixKey.vipTransTimesKey("*"));
        if (CollectionUtils.isEmpty(keys)) {
            return;
        }
        for (String key : keys) {
            ResponseWrap<Device> deviceResponse = remoteDeviceApi.getDeviceByTag(GetDeviceByTagDTO.builder().deviceTag(key).build());
            if (!deviceResponse.getCode().equals(HttpStatus.OK.value())) {
                continue;
            }
            Device device = deviceResponse.getData();
            String[] typeIds = deviceTypes.split(",");
            if (device.getRegionId().equals(regionId)) {
                for (String typeId : typeIds) {
                    if (typeId.equals(device.getDeviceTypeId().toString())) {
                        redisTemplate.opsForHash().increment(RedisPrefixKey.vipTransTimesKey(key), systemCode, num);
                    }
                }
            }
        }
    }

//
//    public void initTimes(String deviceTag){
//        List<TransSystemCode> list = transSystemCodeService.list();
//        if (CollectionUtils.isEmpty(list)){
//            return;
//        }
//        list.forEach(transSystemCode -> {
//            int times = 0;
//            TransVipUserInfo vipUserInfo = transVipUserInfoService.getOne(Wrappers.<TransVipUserInfo>lambdaQuery().eq(TransVipUserInfo::getDeviceTag, deviceTag));
//            if (vipUserInfo == null) {
//                //普通用户调用次数
//                times += transVipConfigService.getDeviceTransTimes(deviceTag, transSystemCode.getServiceCode(), TransVipConfigTypeEnum.NORMAL);
//            } else {
//                //会员调用次数
//                times += transVipConfigService.getDeviceTransTimes(deviceTag, transSystemCode.getServiceCode(), TransVipConfigTypeEnum.VIP);
//            }
//            //临时调用次数
//            times += transVipConfigService.getDeviceTransTimes(deviceTag, transSystemCode.getServiceCode(), TransVipConfigTypeEnum.TEMPORARY);
//
//            redisTemplate.opsForHash().put(RedisPrefixKey.vipTransTimesKey(deviceTag), transSystemCode.getServiceCode(), times);
//        });
//    }

}
