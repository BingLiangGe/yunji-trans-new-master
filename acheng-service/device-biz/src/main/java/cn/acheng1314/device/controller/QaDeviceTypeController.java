package cn.acheng1314.device.controller;

import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import acheng1314.cn.util.AesKeyGender;
import cn.acheng1314.device.dto.QaDeviceTypeAddDTO;
import cn.acheng1314.device.dto.QaDeviceTypePageDTO;
import cn.acheng1314.device.dto.QaDeviceTypeUpdateDTO;
import cn.acheng1314.device.entity.QaBatch;
import cn.acheng1314.device.entity.QaDeviceType;
import cn.acheng1314.device.service.IQaBatchService;
import cn.acheng1314.device.service.IQaDeviceTypeService;
import cn.acheng1314.device.vo.QaDeviceTypeListVO;
import cn.acheng1314.device.vo.QaDeviceTypePageVO;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/qa/device-type")
public class QaDeviceTypeController {

    @Autowired
    private IQaDeviceTypeService qaDeviceTypeService;

    @Autowired
    private IQaBatchService qaBatchService;


    /**
     * 分页查询
     *
     * @param dto
     * @return
     */
    @PostMapping("/page")
    public ResponseWrap<PageVo<QaDeviceTypePageVO>> page(@Validated @RequestBody QaDeviceTypePageDTO dto) {
        //分页查询
        IPage<QaDeviceTypePageVO> convert = qaDeviceTypeService.page(new Page<>(dto.getPageNum(), dto.getPageSize()), Wrappers.<QaDeviceType>lambdaQuery()
                .like(StringUtils.isNotBlank(dto.getDeviceTypeName()), QaDeviceType::getTypeName, dto.getDeviceTypeName())
                .orderByDesc(QaDeviceType::getCreateTime)
        ).convert(type -> {
            QaDeviceTypePageVO vo = new QaDeviceTypePageVO();
            vo.setCount(type.getCount());
            vo.setId(type.getId());
            vo.setDeviceTypeName(type.getTypeName());
            vo.setCreateTime(type.getCreateTime());
            vo.setUpdateTime(type.getUpdateTime());
            return vo;
        });
        return ResponseWrap.<QaDeviceTypePageVO>instance().coverToPage(convert);
    }

    /**
     * 创建设备类型
     *
     * @param dto
     * @return
     */
    @PostMapping("/create")
    public ResponseWrap<Void> create(@Validated @RequestBody QaDeviceTypeAddDTO dto) {
        if (dto.getCount() <= 0 || dto.getCount() > 5) {
            return ResponseWrap.<Void>instance().initHttpCode(HttpStatus.BAD_REQUEST, "只支持1-5之间的个数");
        }
        if (qaDeviceTypeService.count(Wrappers.<QaDeviceType>lambdaQuery().eq(QaDeviceType::getTypeName, dto.getDeviceTypeName())) > 0) {
            return ResponseWrap.<Void>instance().initHttpCode(HttpStatus.CONFLICT, "该类型名称已存在");
        }
        qaDeviceTypeService.save(QaDeviceType.builder(AesKeyGender.genderKey(8), dto.getDeviceTypeName(), dto.getCount()));
        return ResponseWrap.<Void>instance().ok();
    }

    /**
     * 检查设备类型是否存在
     *
     * @return
     */
    @GetMapping("/check/{deviceTypeId}")
    public ResponseWrap<Void> check(@PathVariable("deviceTypeId") String deviceTypeId) {
        int count = qaDeviceTypeService.count(Wrappers.<QaDeviceType>lambdaQuery().eq(QaDeviceType::getId, deviceTypeId));
        return count > 0 ? ResponseWrap.<Void>instance().ok() : ResponseWrap.<Void>instance().initHttpCode(HttpStatus.BAD_REQUEST, "错误的设备类型代码");
    }

    /**
     * 检查设备类型是否存在
     *
     * @return
     */
    @GetMapping("/del/{deviceTypeId}")
    public ResponseWrap<Void> del(@PathVariable("deviceTypeId") String deviceTypeId) {
        if (StringUtils.isBlank(deviceTypeId)) {
            return ResponseWrap.<Void>instance().initHttpCode(HttpStatus.BAD_REQUEST, "deviceTypeId不能为空");
        }
        int count = qaBatchService.count(Wrappers.<QaBatch>lambdaQuery().eq(QaBatch::getDeviceTypeId, deviceTypeId));
        if (count > 0) {
            return ResponseWrap.<Void>instance().initHttpCode(HttpStatus.BAD_REQUEST, "已经存在关联的数据信息，无法删除该设备类型！");
        }
        qaDeviceTypeService.removeById(deviceTypeId);
        return ResponseWrap.<Void>instance().ok();
    }

    /**
     * 修改设备类型
     *
     * @param dto
     * @return
     */
    @PostMapping("/update")
    public ResponseWrap<Void> update(@Validated @RequestBody QaDeviceTypeUpdateDTO dto) {
        if (dto.getCount() <= 0 || dto.getCount() > 5) {
            return ResponseWrap.<Void>instance().initHttpCode(HttpStatus.BAD_REQUEST, "只支持1-5之间的个数");
        }
        QaDeviceType byId = qaDeviceTypeService.getById(dto.getId());
        if (null == byId) {
            return ResponseWrap.<Void>instance().initHttpCode(HttpStatus.NOT_FOUND, "id错误，找不到对应的类型信息");
        }
        byId.setTypeName(dto.getDeviceTypeName());
        byId.setCount(dto.getCount());
        qaDeviceTypeService.updateById(byId);
        return ResponseWrap.<Void>instance().ok();
    }

    /**
     * 获取设备类型列表
     *
     * @return
     */
    @GetMapping("/list")
    public ResponseWrap<List<QaDeviceTypeListVO>> list() {
        List<QaDeviceTypeListVO> collect = qaDeviceTypeService.list().stream().map(type -> QaDeviceTypeListVO.builder(type.getId(), type.getTypeName())).collect(Collectors.toList());
        return ResponseWrap.<List<QaDeviceTypeListVO>>instance().ok(collect);
    }
}
