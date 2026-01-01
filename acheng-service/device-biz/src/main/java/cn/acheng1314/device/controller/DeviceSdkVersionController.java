package cn.acheng1314.device.controller;

import acheng1314.cn.constants.AuthSignTypeEnum;
import acheng1314.cn.constants.SignErrorCodeEnum;
import acheng1314.cn.exceptions.ParamsException;
import acheng1314.cn.exceptions.SignAuthException;
import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.device.dto.DeviceSdkAuthDTO;
import cn.acheng1314.device.dto.DeviceSdkVersionAddDTO;
import cn.acheng1314.device.dto.DeviceSdkVersionPageDTO;
import cn.acheng1314.device.dto.DeviceSdkVersionUpdateDTO;
import cn.acheng1314.device.service.IDeviceSdkVersionService;
import cn.acheng1314.device.utils.SDKAuthHandler;
import cn.acheng1314.device.vo.DeviceSdkVersionPageVO;
import cn.acheng1314.device.vo.DeviceSdkVersionVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.temporal.ChronoField;
import java.util.Date;


/**
 * 设备sdk版本控制
 */
@Slf4j
@RestController
@RequestMapping("/device/sdk")
public class DeviceSdkVersionController {

    @Autowired
    private IDeviceSdkVersionService deviceSdkVersionService;

    @Autowired
    private SDKAuthHandler sdkAuthHandler;

    /**
     * 获取系统当前时间
     * @return
     */
    @GetMapping("/getTimeNow")
    public ResponseWrap<Long> getTimeNow(){
        return ResponseWrap.<Long>instance().ok(LocalDateTime.now().toInstant(ZoneOffset.of("+8")).toEpochMilli());
    }

    /**
     * 添加SDK版本信息
     *
     * @param dto
     * @return
     */
    @PostMapping("/addVersion")
    public ResponseWrap<Void> addVersion(@Validated @RequestBody DeviceSdkVersionAddDTO dto) {
        deviceSdkVersionService.addVersion(dto.getVersion(), dto.getRegionId());
        return ResponseWrap.<Void>instance().ok();
    }

    /**
     * 修改SDK版本信息
     *
     * @param dto
     * @return
     */
    @PostMapping("/updateVersion")
    public ResponseWrap<Void> updateVersion(@Validated @RequestBody DeviceSdkVersionUpdateDTO dto) {
        deviceSdkVersionService.updateVersion(dto.getId());
        return ResponseWrap.<Void>instance().ok();
    }

    /**
     * 分页查询SDK版本信息
     *
     * @param dto
     * @return
     */
    @PostMapping("/page")
    public ResponseWrap<PageVo<DeviceSdkVersionPageVO>> page(@Validated @RequestBody DeviceSdkVersionPageDTO dto) {
        PageVo<DeviceSdkVersionPageVO> page = deviceSdkVersionService.page(dto.getPageNum(), dto.getPageSize());
        return ResponseWrap.<PageVo<DeviceSdkVersionPageVO>>instance().ok(page);
    }

    /**
     * 查询单条SDK版本信息
     *
     * @param version
     * @return
     */
    @GetMapping("/get/{version}/{regionId}")
    public ResponseWrap<DeviceSdkVersionVO> get(@PathVariable("version") String version, @PathVariable("regionId") Integer regionId) {
        DeviceSdkVersionVO byVersion = deviceSdkVersionService.getByVersion(version, regionId);
        if (null == byVersion) return ResponseWrap.<DeviceSdkVersionVO>instance().notFound("不存在的版本号!");
        return ResponseWrap.<DeviceSdkVersionVO>instance().ok(byVersion);
    }


    @PostMapping("/auth")
    public ResponseWrap<Void> aesAuth(@Validated @RequestBody DeviceSdkAuthDTO dto) {
        try {
            AuthSignTypeEnum anEnum = AuthSignTypeEnum.getEnum(dto.getSdkType());
            if (anEnum == null) {
                return ResponseWrap.<Void>instance().init(SignErrorCodeEnum.TYPE_ERROR.getCode(), SignErrorCodeEnum.TYPE_ERROR.getMsg());
            }
            sdkAuthHandler.handler(dto.getVs(), dto.getImei(), anEnum, dto.getAppId(), dto.getSign());
        } catch (SignAuthException exception) {
            return ResponseWrap.<Void>instance().init(exception.getSignErrorCodeEnum().getCode(), exception.getSignErrorCodeEnum().getMsg());
        } catch (ParamsException e) {
            return ResponseWrap.<Void>instance().initHttpCode(HttpStatus.BAD_REQUEST, e.getMessage());
        } catch (Exception e) {
            return ResponseWrap.<Void>instance().initHttpCode(HttpStatus.INTERNAL_SERVER_ERROR, "服务异常");
        }
        return ResponseWrap.<Void>instance().ok();
    }
}
