package cn.acheng1314.device.controller;

import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.device.dto.QaBatchPageDTO;
import cn.acheng1314.device.entity.QaBatch;
import cn.acheng1314.device.entity.QaDevice;
import cn.acheng1314.device.entity.QaDeviceType;
import cn.acheng1314.device.entity.QaFactory;
import cn.acheng1314.device.service.IQaBatchService;
import cn.acheng1314.device.service.IQaDeviceService;
import cn.acheng1314.device.service.IQaDeviceTypeService;
import cn.acheng1314.device.service.IQaFactoryService;
import cn.acheng1314.device.vo.QaBatchPageVO;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/qa/batch")
public class QaBatchController {

    @Autowired
    private IQaBatchService qaBatchService;

    @Autowired
    private IQaFactoryService qaFactoryService;

    @Autowired
    private IQaDeviceService qaDeviceService;

    @Autowired
    private IQaDeviceTypeService qaDeviceTypeService;

    /**
     * 分页查询
     *
     * @param dto
     * @return
     */
    @PostMapping("/page")
    public ResponseWrap<PageVo<QaBatchPageVO>> page(@Validated @RequestBody QaBatchPageDTO dto) {
        //生成字典
        Map<String, String> factoryDir = qaFactoryService.list().stream().collect(Collectors.toMap(QaFactory::getFactoryId, QaFactory::getFactoryName));
        Map<String, String> typeDir = qaDeviceTypeService.list().stream().collect(Collectors.toMap(QaDeviceType::getId, QaDeviceType::getTypeName));

        //分页查询
        IPage<QaBatchPageVO> convert = qaBatchService.page(new Page<>(dto.getPageNum(), dto.getPageSize()), Wrappers.<QaBatch>lambdaQuery()
                .eq(StringUtils.isNotBlank(dto.getBatchId()), QaBatch::getBatchId, dto.getBatchId())
                .eq(StringUtils.isNotBlank(dto.getFactoryId()), QaBatch::getFactoryId, dto.getFactoryId())
                .eq(StringUtils.isNotBlank(dto.getDeviceTypeId()), QaBatch::getDeviceTypeId, dto.getDeviceTypeId())
                .ge(null != dto.getBeginTime(), QaBatch::getCreateTime, dto.getBeginTime())
                .lt(null != dto.getEndTime(), QaBatch::getCreateTime, dto.getEndTime())
                .like(StringUtils.isNotBlank(dto.getTestOperator()), QaBatch::getTestOperator, dto.getTestOperator())
                .orderByDesc(QaBatch::getCreateTime)
        ).convert(batch -> {
            QaBatchPageVO vo = new QaBatchPageVO();
            BeanUtils.copyProperties(batch, vo);
            vo.setFactoryName(factoryDir.get(batch.getFactoryId()));
            vo.setDeviceTypeName(typeDir.get(batch.getDeviceTypeId()));
            return vo;
        });

        return ResponseWrap.<QaBatchPageVO>instance().coverToPage(convert);
    }

    /**
     * 删除设备，以及设备批次
     *
     * @param id
     * @return
     */
    @GetMapping("/del/{id}")
    public ResponseWrap<Void> del(@PathVariable("id") String id) {
        if (StringUtils.isBlank(id)) return ResponseWrap.<Void>instance().initHttpCode(HttpStatus.BAD_REQUEST, "错误的id");
        int count = qaDeviceService.count(Wrappers.<QaDevice>lambdaQuery().eq(QaDevice::getBatchId, id).eq(QaDevice::getStatus, 1));
        if (count > 0) {
            return ResponseWrap.<Void>instance().notFound("批次中已有录入生产的设备，无法删除该批次");
        }
        qaDeviceService.remove(Wrappers.<QaDevice>lambdaQuery().eq(QaDevice::getBatchId, id));
        qaBatchService.removeById(id);
        return ResponseWrap.<Void>instance().ok();
    }

}
