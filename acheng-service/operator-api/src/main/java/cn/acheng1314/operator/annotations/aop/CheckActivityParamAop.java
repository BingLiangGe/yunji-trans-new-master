package cn.acheng1314.operator.annotations.aop;

import acheng1314.cn.exceptions.BusinessException;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.device.dto.GetDeviceByTagsDTO;
import cn.acheng1314.device.dto.GetDeviceTypeDTO;
import cn.acheng1314.device.entity.DeviceType;
import cn.acheng1314.device.feign.RemoteDeviceApi;
import cn.acheng1314.device.feign.RemoteDeviceTypeApi;
import cn.acheng1314.operator.constant.ActivityTypeEnum;
import cn.acheng1314.operator.constant.DeviceResourcesEnum;
import cn.acheng1314.operator.dto.AddActivityDetailDTO;
import cn.acheng1314.operator.dto.CouponResourcesModel;
import cn.acheng1314.region.dto.GetRegionDTO;
import cn.acheng1314.region.entity.Region;
import cn.acheng1314.region.feign.RemoteRegionApi;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.List;

@Aspect
@Component
@Slf4j
public class CheckActivityParamAop {

    @Autowired
    private RemoteDeviceTypeApi remoteDeviceTypeApi;
    @Autowired
    private RemoteDeviceApi remoteDeviceApi;
    @Autowired
    private RemoteRegionApi remoteRegionApi;


    @Pointcut("@annotation(cn.acheng1314.operator.annotations.CheckActivityParam)")
    public void paramPoint() {
    }

    @Before("paramPoint()")
    public void before(JoinPoint joinPoint) {
        try {
            Object[] args = joinPoint.getArgs();
            AddActivityDetailDTO request = (AddActivityDetailDTO) args[0];
            this.check(request);
        } catch (Exception e) {
            throw new BusinessException(e.getMessage());
        }

    }

    @SneakyThrows
    private void check(AddActivityDetailDTO request) {
        try {
            this.checkDeviceField(request);
            String activityType = request.getActivityType();
            Object resourcesModel;
            if (ActivityTypeEnum.RESOURCES.getCode().equals(String.valueOf(activityType))) {
                //设备资源
                resourcesModel = request.getDeviceResourcesModel();
            } else {
                //优惠劵
                resourcesModel = request.getCouponResourcesModel();
            }
            if (null == resourcesModel) {
                throw new BusinessException("参数不能为空");
            }
            boolean useLimit = true;
            if (resourcesModel instanceof CouponResourcesModel) {
                CouponResourcesModel couponResourcesModel = (CouponResourcesModel) resourcesModel;
                useLimit = couponResourcesModel.getUseLimit();
                String resourcesTypes = couponResourcesModel.getResourcesTypes();
                if (StringUtils.isBlank(resourcesTypes)) {
                    throw new BusinessException("可用业务范围参数不能为空！");
                }
                String[] split = resourcesTypes.split(";");
                for (String str : split) {
                    DeviceResourcesEnum resourcesEnum = DeviceResourcesEnum.checkCode(str);
                    if (null == resourcesEnum) {
                        throw new BusinessException("可用业务范围参数不合法！");
                    }
                }
            }
            Field[] declaredFields = resourcesModel.getClass().getDeclaredFields();
            for (Field declaredField : declaredFields) {
                declaredField.setAccessible(true);
                if (declaredField.getName().equals("limitDetail") && !useLimit) {
                    //无须校验跳过限制详情
                    break;
                }
                Object val = declaredField.get(resourcesModel);
                if (null == val) {
                    throw new BusinessException("[" + declaredField.getName() + "]参数不能为空");
                }
            }
        } catch (Exception e) {
            if (e instanceof BusinessException) {
                throw e;
            }
            log.error("参数校验切面异常：{}", e);
            throw new BusinessException(e.getMessage());
        }
    }

    /**
     * 校验指定设备或渠道
     */
    private void checkDeviceField(AddActivityDetailDTO request) {
        try {
            Integer regionId = request.getRegionId();
            Integer[] deviceTypeIds = request.getDeviceTypeIds();
            String[] deviceTags = request.getDeviceTags();
            Boolean status = request.getStatus();
            if (null == status) {
                throw new BusinessException("必须设置状态！");
            }
            boolean deviceIsActivate = request.getDeviceIsActivate();
            if (deviceIsActivate) {
                //已激活
                if (null == deviceTags || deviceTags.length < 1) {
                    if ((null == regionId)
                            || (null == deviceTypeIds || deviceTypeIds.length < 1)) {
                        throw new BusinessException("必须指定参与的设备或者范围！");
                    }
                }
            } else {
                String expireType = request.getExpireType();
                if (StringUtils.isBlank(expireType)) {
                    throw new BusinessException("活动时间类型不能为空！");
                }
                String expireTimeStr = request.getExpireTimeStr();
                if (StringUtils.isBlank(expireTimeStr)) {
                    throw new BusinessException("活动时间不能为空！");
                }
                //未激活
                if ((null == regionId)
                        || (null == deviceTypeIds || deviceTypeIds.length < 1)) {
                    throw new BusinessException("必须指定参与的渠道或者设备型号！");
                }
            }
            //校验设备类型id
            if (null != deviceTypeIds && deviceTypeIds.length > 0) {
                ResponseWrap<List<DeviceType>> typeResponseWrap = remoteDeviceTypeApi.getDeviceTypeByTypeIds(new GetDeviceTypeDTO(Arrays.asList(deviceTypeIds)));
                if (HttpStatus.OK.value() != typeResponseWrap.getCode()) {
                    throw new BusinessException(typeResponseWrap.getMsg());
                }
            }
            //校验区域id
            if (null != regionId) {
                ResponseWrap<Region> responseWrap = remoteRegionApi.getRegion(new GetRegionDTO(regionId));
                if (HttpStatus.OK.value() != responseWrap.getCode()) {
                    throw new BusinessException(responseWrap.getMsg());
                }
            }
            //校验设备编号
            if (null != deviceTags && deviceTags.length > 0) {
                ResponseWrap deviceResponseWrap = remoteDeviceApi.getDeviceByTags(new GetDeviceByTagsDTO(Arrays.asList(deviceTags)));
                if (HttpStatus.OK.value() != deviceResponseWrap.getCode()) {
                    throw new BusinessException(deviceResponseWrap.getMsg());
                }
            }
        } catch (Exception e) {
            throw new BusinessException(e.getMessage());
        }

    }
}
