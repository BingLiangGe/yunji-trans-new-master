package cn.acheng1314.device.controller;

import acheng1314.cn.exceptions.BusinessException;
import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import acheng1314.cn.util.SnowFlake;
import cn.acheng1314.device.dto.*;
import cn.acheng1314.device.entity.QaBatch;
import cn.acheng1314.device.entity.QaDevice;
import cn.acheng1314.device.entity.QaDeviceType;
import cn.acheng1314.device.entity.QaFactory;
import cn.acheng1314.device.service.IQaBatchService;
import cn.acheng1314.device.service.IQaDeviceService;
import cn.acheng1314.device.service.IQaDeviceTypeService;
import cn.acheng1314.device.service.IQaFactoryService;
import cn.acheng1314.device.vo.QaDevicePageVO;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.ibatis.exceptions.PersistenceException;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

@Slf4j
@RestController
@RequestMapping("/qa/device")
public class QaDeviceController {

    @Autowired
    private IQaDeviceService qaDeviceService;

    @Autowired
    private IQaBatchService qaBatchService;

    @Autowired
    private IQaFactoryService qaFactoryService;

    @Autowired
    private IQaDeviceTypeService qaDeviceTypeService;

    /**
     * 分页查询
     *
     * @param dto
     * @return
     */
    @PostMapping("/page")
    public ResponseWrap<PageVo<QaDevicePageVO>> page(@Validated @RequestBody QaDevicePageDTO dto) {
        IPage<QaDevice> page = qaDeviceService.page(new Page<>(dto.getPageNum(), dto.getPageSize()), Wrappers.<QaDevice>lambdaQuery()
                .eq(StringUtils.isNotBlank(dto.getBle()), QaDevice::getBle, dto.getBle())
                .eq(StringUtils.isNotBlank(dto.getBatchId()), QaDevice::getBatchId, dto.getBatchId())
                .eq(StringUtils.isNotBlank(dto.getDeviceTypeId()), QaDevice::getDeviceTypeId, dto.getDeviceTypeId())
                .eq(StringUtils.isNotBlank(dto.getFactoryId()), QaDevice::getFactoryId, dto.getFactoryId())
                .eq(null != dto.getStatus(), QaDevice::getStatus, dto.getStatus())
                .ge(null != dto.getTestBeginTime(), QaDevice::getTestCreateTime, dto.getTestBeginTime())
                .lt(null != dto.getTestEndTime(), QaDevice::getTestCreateTime, dto.getTestEndTime())
                .ge(null != dto.getReleaseBeginTime(), QaDevice::getReleaseCreateTime, dto.getReleaseBeginTime())
                .lt(null != dto.getReleaseEndTime(), QaDevice::getReleaseCreateTime, dto.getReleaseEndTime())
                .like(StringUtils.isNotBlank(dto.getReleaseOperator()), QaDevice::getReleaseOperator, dto.getReleaseOperator())
                .like(StringUtils.isNotBlank(dto.getTestOperator()), QaDevice::getTestOperator, dto.getTestOperator())
                .orderByDesc(QaDevice::getId)
        );
        //生成字典
        Map<String, String> factoryDir = qaFactoryService.list().stream().collect(Collectors.toMap(QaFactory::getFactoryId, QaFactory::getFactoryName));
        Map<String, String> typeDir = qaDeviceTypeService.list().stream().collect(Collectors.toMap(QaDeviceType::getId, QaDeviceType::getTypeName));
        IPage<QaDevicePageVO> convert = page.convert(device -> {
            QaDevicePageVO vo = new QaDevicePageVO();
            BeanUtils.copyProperties(device, vo);
            vo.setBle(device.getBle());
            if (vo.getReleaseOperator().equalsIgnoreCase("NULL")) {
                vo.setReleaseOperator(null);
            }
            vo.setFactoryName(factoryDir.get(device.getFactoryId()));
            vo.setDeviceTypeName(typeDir.get(device.getDeviceTypeId()));
            return vo;
        });
        return ResponseWrap.<QaDevicePageVO>instance().coverToPage(convert);
    }


    /**
     * 批量添加测试设备
     *
     * @return
     */
    @PostMapping("/add-batch")
    @Transactional(rollbackFor = Exception.class)
    public ResponseWrap<Void> addBatch(@Validated @RequestBody QaDeviceAddDTO dto) {
        if (qaFactoryService.count(Wrappers.<QaFactory>lambdaQuery().eq(QaFactory::getFactoryId, dto.getFactoryId())) < 1) {
            return ResponseWrap.<Void>instance().notFound("工厂id不存在");
        }
        if (qaDeviceTypeService.count(Wrappers.<QaDeviceType>lambdaQuery().eq(QaDeviceType::getId, dto.getDeviceTypeId())) < 1) {
            return ResponseWrap.<Void>instance().notFound("设备类型id不存在");
        }
        //生成批次id
        String batchId = SnowFlake.nextStrId();
        //保存录入批次信息
        qaBatchService.save(QaBatch.builder(batchId, dto.getFactoryId(), dto.getDeviceTypeId(), dto.getTestOperator()));
        //对象重组
        List<QaDevice> collect = dto.getDeviceTags().stream().map(deviceTag -> {
            QaDevice qaDevice = new QaDevice();
            qaDevice.setTestOperator(dto.getTestOperator());
            qaDevice.setFactoryId(dto.getFactoryId());
            qaDevice.setBatchId(batchId);
            qaDevice.setDeviceTypeId(dto.getDeviceTypeId());
            qaDevice.setBle(deviceTag);
            qaDevice.setStatus(0);
            return qaDevice;
        }).collect(Collectors.toList());
        //分批保存至数据库
        try {
            divide(collect, 500).forEach(devices -> qaDeviceService.saveBatch(devices));
        } catch (PersistenceException e) {
            String duplicateEntryKey = getDuplicateEntryKeyByMessage(e.getMessage());
            if (StringUtils.isBlank(duplicateEntryKey)) throw e;
            throw new BusinessException(String.format("存在重复的编号：%s", duplicateEntryKey));
        }
        return ResponseWrap.<Void>instance().ok();
    }


    /**
     * 强制修改ic
     *
     * @param dto
     * @return
     */
    @PostMapping("/update-ic")
    public ResponseWrap<Void> updateIc(@Validated @RequestBody QaDeviceIcChangeDTO dto) {
        boolean update = qaDeviceService.changeIc(dto);
        return update ? ResponseWrap.<Void>instance().ok() : ResponseWrap.<Void>instance().fail("修改失败，ble不存在");
    }

    /**
     * 通过ble获取ic，或者通过ic获取ble
     *
     * @param dto
     * @return
     */
    @PostMapping("/get-ble-ic")
    public ResponseWrap<QaDeviceReleaseSubDTO> getBleIc(@Validated @RequestBody QaDeviceReleaseSubDTO dto) {
        QaDevice one = qaDeviceService.getOne(Wrappers.<QaDevice>lambdaQuery()
                .eq(StringUtils.isNotBlank(dto.getBle()), QaDevice::getBle, dto.getBle())
                .eq(StringUtils.isNotBlank(dto.getIc()), QaDevice::getIc, dto.getIc())
        );
        if (null != one) {
            QaDeviceReleaseSubDTO qaDeviceReleaseSubDTO = new QaDeviceReleaseSubDTO();
            qaDeviceReleaseSubDTO.setBle(one.getBle());
            qaDeviceReleaseSubDTO.setIc(one.getIc());
            return ResponseWrap.<QaDeviceReleaseSubDTO>instance().ok(qaDeviceReleaseSubDTO);
        }
        return ResponseWrap.<QaDeviceReleaseSubDTO>instance().initHttpCode(HttpStatus.BAD_REQUEST, "错误的BLE或IC");
    }

    /**
     * 校验ic是否激活
     *
     * @param devises
     * @return
     */
    @PostMapping("/check-release")
    public ResponseWrap<List<QaDeviceReleaseSubDTO>> checkRelease(@Validated @RequestBody List<QaDeviceReleaseSubDTO> devises) {
        return ResponseWrap.<List<QaDeviceReleaseSubDTO>>instance().ok(
                devises.stream()
                        .filter(item -> qaDeviceService.count(Wrappers.<QaDevice>lambdaQuery().eq(QaDevice::getIc, item.getIc())) > 0)
                        .collect(Collectors.toList())
        );
    }


    /**
     * 激活发布
     *
     * @param dto
     * @return
     */
    @PostMapping("/release")
    public ResponseWrap<Void> release(@Validated @RequestBody QaDeviceReleaseDTO dto) {
        List<QaDeviceReleaseSubDTO> bleInfo = dto.getBleInfo();
        if (null == qaFactoryService.getById(dto.getFactoryId())) {
            return ResponseWrap.<Void>instance().initHttpCode(HttpStatus.BAD_REQUEST, "工厂代码错误");
        }
        if (null == qaDeviceTypeService.getById(dto.getDeviceTypeId())) {
            return ResponseWrap.<Void>instance().initHttpCode(HttpStatus.BAD_REQUEST, "设备类型代码错误");
        }
        for (QaDeviceReleaseSubDTO subDTO : bleInfo) {
            QaDevice qaDevice = qaDeviceService.getOne(Wrappers.<QaDevice>lambdaQuery().eq(QaDevice::getIc, subDTO.getIc()));
            if (qaDevice == null) {
                QaDevice device = new QaDevice();
                device.setBle(subDTO.getBle());
                device.setIc(subDTO.getIc());
                device.setReleaseOperator(dto.getReleaseOperator());
                device.setFactoryId(dto.getFactoryId());
                device.setStatus(1);
                device.setDeviceBtL(dto.getDeviceBtL());
                device.setDeviceBtR(dto.getDeviceBtR());
                device.setLog(dto.getMemo());
                device.setDeviceTypeId(dto.getDeviceTypeId());
                qaDeviceService.save(device);
                continue;
            }
            if (!subDTO.getBle().equals(qaDevice.getBle())) {
                qaDevice.setBle(subDTO.getBle());
                qaDeviceService.updateById(qaDevice);
            }
        }
        return ResponseWrap.<Void>instance().ok();
    }

    /**
     * 删除设备
     *
     * @param id
     * @return
     */
    @GetMapping("/del/{id}")
    public ResponseWrap<Void> del(@PathVariable("id") Long id) {
        if (null == id || 0 == id) return ResponseWrap.<Void>instance().initHttpCode(HttpStatus.BAD_REQUEST, "错误的id");
        QaDevice device = qaDeviceService.getById(id);
        if (null == device) {
            return ResponseWrap.<Void>instance().notFound("id错误，无法定位到对应的设备！");
        }
        if (1 == device.getStatus()) {
            return ResponseWrap.<Void>instance().initHttpCode(HttpStatus.BAD_REQUEST, "该设备已经投入生产，无法删除");
        }
        qaDeviceService.removeById(id);
        //如果设备批次中，已经不存在设备了，连带批次也删除
        if (qaBatchService.count(Wrappers.<QaBatch>lambdaQuery().eq(QaBatch::getBatchId, device.getBatchId())) == 0) {
            qaBatchService.removeById(device.getBatchId());
        }
        return ResponseWrap.<Void>instance().ok();
    }

    /**
     * 检查ble是否存在
     *
     * @param ble
     * @return
     */
    @GetMapping("/check/{ble}/{ic}")
    public ResponseWrap<Void> check(@PathVariable("ble") String ble, @PathVariable("ic") String ic) {
        if (StringUtils.isBlank(ble)) {
            return ResponseWrap.<Void>instance().initHttpCode(HttpStatus.BAD_REQUEST, "ble不能为空");
        }
        if (StringUtils.isBlank(ic)) {
            return ResponseWrap.<Void>instance().initHttpCode(HttpStatus.BAD_REQUEST, "ic不能为空");
        }
        QaDevice device = qaDeviceService.getOne(Wrappers.<QaDevice>lambdaQuery().eq(QaDevice::getBle, ble));
        if (null == device) {
            return ResponseWrap.<Void>instance().initHttpCode(HttpStatus.NOT_FOUND, "ble错误，未找到对应的设备");
        }
        if (device.getStatus() != 1) {
            return ResponseWrap.<Void>instance().initHttpCode(HttpStatus.BAD_REQUEST, "该设备未测试通过，未发布生产");
        }
        if (!ic.equals(device.getIc())) {
            return ResponseWrap.<Void>instance().initHttpCode(HttpStatus.BAD_REQUEST, "错误的ic号，传入ic与入库设备的ic不匹配");
        }
        return ResponseWrap.<Void>instance().ok();
    }

    /**
     * 修改设备号
     *
     * @param dto
     * @return
     */
    @PostMapping("/update")
    public ResponseWrap<Void> update(@Validated @RequestBody QaDeviceUpdateDTO dto) {
        boolean update = qaDeviceService.update(
                Wrappers.<QaDevice>lambdaUpdate().set(QaDevice::getBle, dto.getBle())
                        .eq(QaDevice::getId, dto.getId())
                        .eq(QaDevice::getStatus, 0)
        );
        return update ? ResponseWrap.<Void>instance().ok() : ResponseWrap.<Void>instance().initHttpCode(HttpStatus.BAD_REQUEST, "设备不存在或设备已投入生产，无法修改");
    }

    /**
     * 批量录入切割
     *
     * @param origin
     * @param pageSize
     * @param <T>
     * @return
     */
    private <T> List<List<T>> divide(List<T> origin, int pageSize) {
        int page = BigDecimal.valueOf(origin.size()).divide(BigDecimal.valueOf(pageSize), 0, BigDecimal.ROUND_UP).intValue();
        return IntStream.range(0, page).
                boxed().map(i -> {
            int start = i * pageSize;
            int end = Math.min(start + pageSize, origin.size());
            return origin.subList(start, end);
        }).collect(Collectors.toList());
    }

    /**
     * 从sql报错信息中取出重复key的值
     *
     * @param message
     */
    private String getDuplicateEntryKeyByMessage(String message) {
        //Duplicate entry 'aszdzzdzsd' for key
        String errorMessage = "Duplicate entry";
        if (message.contains(errorMessage)) {
            StringBuilder sb = new StringBuilder();
            char[] chars = message.toCharArray();
            int count = 0;
            for (int i = message.indexOf(errorMessage); i < chars.length; i++) {
                if ('\'' == (chars[i])) {
                    count++;
                    continue;
                }
                if (count == 1) sb.append(chars[i]);
                if (count == 2) break;
            }
            return sb.toString();
        }
        return null;
    }

}
