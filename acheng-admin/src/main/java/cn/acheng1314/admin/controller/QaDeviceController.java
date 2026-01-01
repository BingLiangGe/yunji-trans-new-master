package cn.acheng1314.admin.controller;

import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.admin.security.entity.JwtUser;
import cn.acheng1314.device.dto.*;
import cn.acheng1314.device.feign.RemoteQaDeviceApi;
import cn.acheng1314.device.vo.QaDevicePageVO;
import cn.acheng1314.system.entity.SysAdminUser;
import cn.acheng1314.system.feign.RemoteSysAdminUserService;
import cn.afterturn.easypoi.excel.ExcelImportUtil;
import cn.afterturn.easypoi.excel.entity.ImportParams;
import cn.afterturn.easypoi.excel.entity.result.ExcelImportResult;
import lombok.SneakyThrows;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/qa/device")
public class QaDeviceController {

    @Autowired
    private RemoteQaDeviceApi remoteQaDeviceApi;

    @Autowired
    private RemoteSysAdminUserService remoteSysAdminUserService;

    /**
     * 分页查询
     *
     * @param dto
     * @return
     */
    @PostMapping("/page")
    public ResponseWrap<PageVo<QaDevicePageVO>> page(@Validated @RequestBody QaDevicePageDTO dto) {
        return remoteQaDeviceApi.page(dto);
    }

    /**
     * 批量添加测试设备
     *
     * @return
     */
    @SneakyThrows
    @PostMapping("/add-batch")
    public ResponseWrap<Void> addBatch(@RequestParam("factoryId") String factoryId, @RequestParam("deviceTypeId") String deviceTypeId, @RequestParam("file") MultipartFile file, @RequestParam("userId") Long userId) {
        ResponseWrap<SysAdminUser> adminUserByUserName = remoteSysAdminUserService.getAdminUserById(userId);

        if (HttpStatus.OK.value() != adminUserByUserName.getCode() || null == adminUserByUserName.getData()) {
            return ResponseWrap.<Void>instance().initHttpCode(HttpStatus.NOT_FOUND, "找不到userId对应的用户");
        }

        if (null == file || file.isEmpty()) {
            return ResponseWrap.<Void>instance().initHttpCode(HttpStatus.BAD_REQUEST, "文件不能为空");
        }

        String originalFilename = file.getOriginalFilename();
        if (StringUtils.isBlank(originalFilename) || !originalFilename.endsWith(".xls") && !originalFilename.endsWith(".xlsx")) {
            return ResponseWrap.<Void>instance().initHttpCode(HttpStatus.BAD_REQUEST, "文件格式错误！");
        }

        ImportParams importParams = new ImportParams();
        importParams.setNeedVerify(true);
        ExcelImportResult<AddDeviceExeclDTO> objectExcelImportResult = ExcelImportUtil.importExcelMore(file.getInputStream(), AddDeviceExeclDTO.class, importParams);
        List<AddDeviceExeclDTO> dtoList = objectExcelImportResult.getList();

        if (dtoList.size() < 1) {
            return ResponseWrap.<Void>instance().initHttpCode(HttpStatus.BAD_REQUEST, "导入数据不能为空");
        }

        if (dtoList.size() > 1000) {
            return ResponseWrap.<Void>instance().initHttpCode(HttpStatus.BAD_REQUEST, "导入数据条数不能超过500条");
        }

        QaDeviceAddDTO qaDeviceAddDTO = new QaDeviceAddDTO();
        qaDeviceAddDTO.setDeviceTags(dtoList.stream().map(AddDeviceExeclDTO::getTag).collect(Collectors.toList()));
        qaDeviceAddDTO.setFactoryId(factoryId);
        qaDeviceAddDTO.setDeviceTypeId(deviceTypeId);
        qaDeviceAddDTO.setTestOperator(adminUserByUserName.getData().getNickname());
        return remoteQaDeviceApi.addBatch(qaDeviceAddDTO);
    }

    /**
     * 修改设备号
     *
     * @param dto
     * @return
     */
    @PostMapping("/update")
    public ResponseWrap<Void> update(@Validated @RequestBody QaDeviceUpdateDTO dto) {
        return remoteQaDeviceApi.update(dto);
    }

    /**
     * 删除设备
     *
     * @param id
     * @return
     */
    @GetMapping("/del/{id}")
    public ResponseWrap<Void> del(@PathVariable("id") Long id) {
        return remoteQaDeviceApi.del(id);
    }

    @PostMapping("/update-ic")
    public ResponseWrap<Void> updateIc(@RequestBody QaDeviceIcChangeDTO dto, @AuthenticationPrincipal JwtUser user) {
        dto.setAdminUserId(user.getId());
        return remoteQaDeviceApi.updateIc(dto);
    }

    @PostMapping("/get-ble-ic")
    ResponseWrap<QaDeviceReleaseSubDTO> getBleIc(@Validated @RequestBody QaDeviceReleaseSubDTO dto){
        return remoteQaDeviceApi.getBleIc(dto);
    }

}
