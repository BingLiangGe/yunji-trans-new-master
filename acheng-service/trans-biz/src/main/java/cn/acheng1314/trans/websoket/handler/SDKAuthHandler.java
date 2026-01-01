package cn.acheng1314.trans.websoket.handler;

import acheng1314.cn.constants.AuthSignTypeEnum;
import acheng1314.cn.constants.SignErrorCodeEnum;
import acheng1314.cn.exceptions.SignAuthException;
import acheng1314.cn.exceptions.ValidFailedException;
import acheng1314.cn.model.AuthSignModel;
import acheng1314.cn.model.ResponseWrap;
import acheng1314.cn.util.AesKeyGender;
import acheng1314.cn.util.DynamicCodeUtil;
import cn.acheng1314.device.dto.GetDeviceByTagDTO;
import cn.acheng1314.device.entity.Device;
import cn.acheng1314.device.feign.RemoteDeviceApi;
import cn.acheng1314.device.feign.RemoteDeviceSdkVersionApi;
import cn.acheng1314.device.vo.DeviceSdkVersionVO;
import cn.acheng1314.region.dto.GetRegionDTO;
import cn.acheng1314.region.entity.Region;
import cn.acheng1314.region.feign.RemoteRegionApi;
import cn.acheng1314.trans.enums.VersionTagEnum;
import cn.acheng1314.user.entity.RegionMobile;
import cn.acheng1314.user.feign.RemoteRegionMobileApi;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Arrays;

/**
 * SDK授权校验处理器
 *
 * @author X-TAN
 */
@Slf4j
@Component
public class SDKAuthHandler {

    @Autowired
    private RemoteDeviceSdkVersionApi remoteDeviceSdkVersionApi;

    @Autowired
    private RemoteDeviceApi remoteDeviceApi;

    @Autowired
    private RemoteRegionApi remoteRegionApi;

    @Autowired
    private RemoteRegionMobileApi remoteRegionMobileApi;

    /**
     * sdk授权处理
     *
     * @param sdkVersion sdk版本号
     * @param type       连接设备类型
     * @param imei       手机号/或者设备号
     * @param sign       需要解密的AES字符串
     */
    public AuthSignModel handler(String sdkVersion, String imei, AuthSignTypeEnum type, String sign) {
        switch (type) {
            case DEVICE:
            case TWS: {
                ResponseWrap<Device> responseWrap = remoteDeviceApi.getDeviceByTag(GetDeviceByTagDTO.builder().deviceTag(imei).build());
                if (HttpStatus.OK.value() != responseWrap.getCode() || responseWrap.getData() == null) {
                    throw new SignAuthException(SignErrorCodeEnum.DEVICE_NOT_FOUND);
                }
                AuthSignModel authSignModel = handler(responseWrap.getData().getRegionId(), sdkVersion, sign);
                // 设备特殊值校对，入库云管家系统中的设备特殊值是否与该值匹配。
                if (!StringUtils.equals(responseWrap.getData().getSignCode(), authSignModel.getKey())) {
                    throw new SignAuthException(SignErrorCodeEnum.SPECIAL_VALUE_CHECK_FAIL);
                }
                return authSignModel;
            }
            case MOBILE: {
                ResponseWrap<RegionMobile> byMobile = remoteRegionMobileApi.getByMobile(imei);
                if (HttpStatus.OK.value() != byMobile.getCode() || byMobile.getData() == null) {
                    throw new SignAuthException(SignErrorCodeEnum.USER_NOT_FOUND);
                }
                return handler(byMobile.getData().getRegionId(), sdkVersion, sign);
            }
        }
        return null;
    }

    /**
     * 统一校验并返回解密后的结果
     *
     * @param regionId   渠道id
     * @param sdkVersion sdk版本号
     * @param sign       签名串
     */
    private AuthSignModel handler(Integer regionId, String sdkVersion, String sign) {
        // 检查SDK版本是否正确并且返回SDK版本信息
        DeviceSdkVersionVO versionVO = checkSdkVersionAndGet(sdkVersion, regionId);

        // 通过SDK版本信息解析AES字符串
        AuthSignModel authSignModel = resolverSign(sign, versionVO);

        // 动态码校对，通过版本号查询到对应的动态码组，尝试校对动态码的匹配性。
        if (!DynamicCodeUtil.check(authSignModel.getCode(), versionVO.getKey(), versionVO.getKeyLocationGroup())) {
            throw new SignAuthException(SignErrorCodeEnum.DYNAMIC_CODE_CHECK_FAIL);
        }

        // 版本号校验（是否匹配对应的后台版本）
        if (Arrays.stream(VersionTagEnum.values()).noneMatch(value -> StringUtils.equals(value.getTag(), authSignModel.getApiVersion()))) {
            throw new SignAuthException(SignErrorCodeEnum.API_VERSION_CHECK_FAIL);
        }

        // 渠道商户号是否匹配
        ResponseWrap<Region> region = remoteRegionApi.getRegion(GetRegionDTO.builder().regionId(regionId).build());
        if (!StringUtils.equals(region.getData().getCode(), authSignModel.getAppId())) {
            throw new SignAuthException(SignErrorCodeEnum.APPIP_CHECK_FAIL);
        }

//        // 时间校验
//        long diff;
//        try {
//            //是否大于5分钟
//            long now = LocalDateTime.now().toInstant(ZoneOffset.of("+8")).toEpochMilli();
//            log.info("当前时间为{}, 传入时间为{}", now, authSignModel.getTime());
//            diff = now - Long.parseLong(authSignModel.getTime());
//        } catch (Exception exception) {
//            log.error("日期解析出错：", exception);
//            throw new SignAuthException(SignErrorCodeEnum.PARSE_DATE_ERROR);
//        }
//        //如果时间超前了60S，或者过期时效在5分钟内，该签名有效
//        if (diff < -5L * 60 * 1000L || diff > 5 * 60 * 1000L) {
//            throw new SignAuthException(SignErrorCodeEnum.DATE_EXPIRE);
//        }
        return authSignModel;
    }


    /**
     * 通过SDK版本信息解析AES字符串
     *
     * @param sign
     * @return
     */
    private AuthSignModel resolverSign(String sign, DeviceSdkVersionVO versionVO) {
        // 开始尝试解密AES字符串
        try {
            String str = AesKeyGender.check(sign, versionVO.getAesGroup());
            AuthSignModel authSignModel = JSON.parseObject(str, AuthSignModel.class);
            log.info("解密后的字符串：{}", str);
            return authSignModel;
        } catch (ValidFailedException e) {
            throw new SignAuthException(SignErrorCodeEnum.SIGN_CANT_RESOLVED);
        }
    }

    /**
     * 检查SDK版本是否正确并且返回SDK版本信息
     *
     * @param sdkVersion sdk版本号
     * @param regionId   渠道id
     * @return
     */
    private DeviceSdkVersionVO checkSdkVersionAndGet(String sdkVersion, Integer regionId) {
        ResponseWrap<DeviceSdkVersionVO> sdkVersionResponse = remoteDeviceSdkVersionApi.get(sdkVersion, regionId);
        //检查SDK版本号是否正确
        if (HttpStatus.OK.value() != sdkVersionResponse.getCode()) {
            if (HttpStatus.NOT_FOUND.value() == sdkVersionResponse.getCode())
                throw new SignAuthException(SignErrorCodeEnum.SDK_VERSION_NOT_FOUND);
            else
                throw new SignAuthException(SignErrorCodeEnum.INTERNAL_SERVER_ERROR);
        }
        return sdkVersionResponse.getData();
    }
}
