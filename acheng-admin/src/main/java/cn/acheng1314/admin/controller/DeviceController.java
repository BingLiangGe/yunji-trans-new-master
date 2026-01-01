package cn.acheng1314.admin.controller;

import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.admin.enums.DeviceSignCodeEnum;
import cn.acheng1314.device.dto.*;
import cn.acheng1314.device.entity.Device;
import cn.acheng1314.device.feign.RemoteDeviceApi;
import cn.acheng1314.device.vo.DeviceVO;
import cn.afterturn.easypoi.excel.ExcelImportUtil;
import cn.afterturn.easypoi.excel.entity.ImportParams;
import cn.afterturn.easypoi.excel.entity.result.ExcelImportResult;
import com.alibaba.fastjson.JSON;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import java.util.List;

@RestController
@RequestMapping("/device")
@Api(description = "设备控制器")
@AllArgsConstructor
@Slf4j
public class DeviceController {

    private final RemoteDeviceApi remoteDeviceApi;

    @PostMapping("/add")
    @ApiOperation(value = "添加设备")
    public ResponseWrap<Void> add(@Validated @RequestBody DeviceDTO dto) {
        if (StringUtils.isBlank(dto.getSignCode()))
            dto.setSignCode(DeviceSignCodeEnum.DEFAULT.getSignCode());
        return remoteDeviceApi.add(dto);
    }

    @PostMapping("/update")
    @ApiOperation(value = "修改设备，提供设备类型、批号、说明、入库时间修改")
    public ResponseWrap<Void> update(@Validated @RequestBody UpdateDeviceDTO dto) {
        return remoteDeviceApi.update(dto);
    }

    @PostMapping("/del")
    @ApiOperation(value = "删除设备")
    public ResponseWrap<Void> del(@Validated @RequestBody DelDeviceDTO dto) {
        return remoteDeviceApi.del(dto);
    }

    @PostMapping("/page/loginPage")
    @ApiOperation(value = "入库设备分页查询")
    public ResponseWrap<PageVo<DeviceVO>> loginPage(@Validated @RequestBody DevicePageDTO dto) {
        return remoteDeviceApi.loginPage(dto);
    }

    @PostMapping("/changeRegion")
    @ApiOperation("切换渠道")
    public ResponseWrap<Boolean> changeRegion(@Validated @RequestBody DeviceRegionDTO dto) {
        return remoteDeviceApi.changeRegion(dto);
    }

    @PostMapping("/getDeviceByRegion")
    @ApiOperation(value = "根据渠道查询设备，支持批量")
    public ResponseWrap<List<Device>> getDeviceByRegion(@Validated @RequestBody GetDeviceByRegionDTO dto) {
        return remoteDeviceApi.getDeviceByRegion(dto);
    }

    @SneakyThrows
    @ApiOperation("批量入库")
    @PostMapping(value = "/addBatch")
    public ResponseWrap<Void> addBatch(HttpServletRequest request, @RequestParam("file") MultipartFile file) {
        log.info("execl批量入库");
        if (file.isEmpty()) {
            return ResponseWrap.<Void>instance().initHttpCode(HttpStatus.BAD_REQUEST, "文件不能为空");
        }
        // 渠道id
        String originalFilename = file.getOriginalFilename();
        if (!originalFilename.endsWith(".xls") && !originalFilename.endsWith(".xlsx")) {
            return ResponseWrap.<Void>instance().initHttpCode(HttpStatus.BAD_REQUEST, "文件格式错误！");
        }
        String regionId = request.getParameter("regionId");
        if (StringUtils.isBlank(regionId)) {
            return ResponseWrap.<Void>instance().initHttpCode(HttpStatus.BAD_REQUEST, "设备渠道不能为空");
        }
        // 设备批号
        String lotCode = request.getParameter("lotCode");
        if (StringUtils.isBlank(lotCode)) {
            return ResponseWrap.<Void>instance().initHttpCode(HttpStatus.BAD_REQUEST, "设备批号不能为空");
        }
        // 设备类型
        String deviceTypeId = request.getParameter("deviceTypeId");
        if (StringUtils.isBlank(deviceTypeId)) {
            return ResponseWrap.<Void>instance().initHttpCode(HttpStatus.BAD_REQUEST, "设备类型不能为空");
        }
        // 备注
        String remark = request.getParameter("remark");
        if (StringUtils.isBlank(remark)) {
            return ResponseWrap.<Void>instance().initHttpCode(HttpStatus.BAD_REQUEST, "备注信息不能为空");
        }
        ImportParams importParams = new ImportParams();
//        importParams.setHeadRows(0);
        //需要验证
        importParams.setNeedVerify(true);
        ExcelImportResult<AddDeviceExeclDTO> objectExcelImportResult = ExcelImportUtil.importExcelMore(file.getInputStream(), AddDeviceExeclDTO.class, importParams);
        List<AddDeviceExeclDTO> dtoList = objectExcelImportResult.getList();
        log.info("Excel解析后的结果成功:{}", JSON.toJSONString(dtoList.size()));
        if (dtoList.size() < 1) {
            return ResponseWrap.<Void>instance().initHttpCode(HttpStatus.BAD_REQUEST, "导入数据不能为空");
        }
        if (dtoList.size() > 500) {
            return ResponseWrap.<Void>instance().initHttpCode(HttpStatus.BAD_REQUEST, "导入数据条数不能超过500条");
        }
        String signCode = request.getParameter("signCode");
        if (StringUtils.isBlank(signCode))
            signCode = DeviceSignCodeEnum.DEFAULT.getSignCode();
        AddBatchDeviceDTO deviceDTO = new AddBatchDeviceDTO();
        deviceDTO.setSignCode(signCode);
        deviceDTO.setDeviceTypeId(Integer.valueOf(deviceTypeId));
        deviceDTO.setLotCode(lotCode);
        deviceDTO.setTagList(dtoList);
        deviceDTO.setRegionId(Integer.valueOf(regionId));
        deviceDTO.setRemark(remark);
        return remoteDeviceApi.addBatch(deviceDTO);
    }

    @ApiOperation("模糊查询设备编号")
    @GetMapping("/matchDeviceByTag/{deviceTag}")
    public ResponseWrap<List<Device>> matchDeviceByTag(@PathVariable("deviceTag") String deviceTag) {
        return this.remoteDeviceApi.matchDeviceByTag(deviceTag);
    }
}
