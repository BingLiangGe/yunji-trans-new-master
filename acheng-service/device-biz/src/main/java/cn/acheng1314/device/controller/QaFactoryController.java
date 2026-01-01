package cn.acheng1314.device.controller;

import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import acheng1314.cn.util.AesKeyGender;
import cn.acheng1314.device.dto.QaFactoryCreateDTO;
import cn.acheng1314.device.dto.QaFactoryPageDTO;
import cn.acheng1314.device.dto.QaFactoryUpdateDTO;
import cn.acheng1314.device.entity.QaBatch;
import cn.acheng1314.device.entity.QaFactory;
import cn.acheng1314.device.service.IQaBatchService;
import cn.acheng1314.device.service.IQaFactoryService;
import cn.acheng1314.device.vo.QaFactoryListVO;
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
@RequestMapping("/qa/factory")
public class QaFactoryController {

    @Autowired
    private IQaFactoryService qaFactoryService;

    @Autowired
    private IQaBatchService qaBatchService;

    /**
     * 分页查询
     *
     * @param dto
     * @return
     */
    @PostMapping("/page")
    public ResponseWrap<PageVo<QaFactory>> page(@Validated @RequestBody QaFactoryPageDTO dto) {
        IPage<QaFactory> page = qaFactoryService.page(new Page<>(dto.getPageNum(), dto.getPageSize()), Wrappers.<QaFactory>lambdaQuery()
                .like(StringUtils.isNotBlank(dto.getFactoryName()), QaFactory::getFactoryName, dto.getFactoryName())
                .orderByDesc(QaFactory::getCreateTime)
        );
        return ResponseWrap.<QaFactory>instance().coverToPage(page);
    }

    /**
     * 查询工厂列表(下拉框列表)
     *
     * @return
     */
    @GetMapping("/list")
    public ResponseWrap<List<QaFactoryListVO>> page() {
        List<QaFactoryListVO> collect = qaFactoryService.list().stream().map(item -> QaFactoryListVO.builder(item.getFactoryId(), item.getFactoryName())).collect(Collectors.toList());
        return ResponseWrap.<List<QaFactoryListVO>>instance().ok(collect);
    }

    /**
     * 检查工厂是否存在
     *
     * @return
     */
    @GetMapping("/check/{factoryId}")
    public ResponseWrap<Void> check(@PathVariable("factoryId") String factoryId) {
        int count = qaFactoryService.count(Wrappers.<QaFactory>lambdaQuery().eq(QaFactory::getFactoryId, factoryId));
        return count > 0 ? ResponseWrap.<Void>instance().ok() : ResponseWrap.<Void>instance().initHttpCode(HttpStatus.BAD_REQUEST, "错误的工厂代码");
    }



    /**
     * 创建工厂
     *
     * @param dto
     * @return
     */
    @PostMapping("/create")
    public ResponseWrap<Void> create(@Validated @RequestBody QaFactoryCreateDTO dto) {
        List<QaFactory> list = qaFactoryService.list();
        //名称防重
        if (list.stream().anyMatch(factory -> factory.getFactoryName().equalsIgnoreCase(dto.getFactoryName()))) {
            return ResponseWrap.<Void>instance().initHttpCode(HttpStatus.BAD_REQUEST, "该工厂名称已经存在");
        }

        //生成唯一键
        List<String> collect = list.stream().map(QaFactory::getFactoryId).collect(Collectors.toList());
        String factoryId = AesKeyGender.genderKey(6).toUpperCase();
        while (collect.contains(factoryId)) factoryId = AesKeyGender.genderKey(6).toUpperCase();

        //入库保存
        qaFactoryService.save(
                QaFactory.builder(factoryId, dto.getFactoryName(), dto.getFactoryAddress())
        );
        return ResponseWrap.<Void>instance().ok();
    }


    /**
     * 修改工厂信息
     *
     * @param dto
     * @return
     */
    @PostMapping("/update")
    public ResponseWrap<Void> update(@Validated @RequestBody QaFactoryUpdateDTO dto) {
        QaFactory qaFactory = new QaFactory();
        qaFactory.setFactoryId(dto.getFactoryId());
        qaFactory.setFactoryAddress(dto.getFactoryAddress());
        qaFactory.setFactoryName(dto.getFactoryName());
        qaFactoryService.updateById(qaFactory);
        return ResponseWrap.<Void>instance().ok();
    }


    /**
     * 删除工厂
     *
     * @param factoryId 工厂id
     * @return
     */
    @GetMapping("/del/{factoryId}")
    public ResponseWrap<Void> del(@PathVariable("factoryId") String factoryId) {
        if (StringUtils.isBlank(factoryId)) {
            return ResponseWrap.<Void>instance().initHttpCode(HttpStatus.BAD_REQUEST, "factoryId不能为空");
        }
        int count = qaBatchService.count(Wrappers.<QaBatch>lambdaQuery().eq(QaBatch::getFactoryId, factoryId));
        if (count > 0) return ResponseWrap.<Void>instance().initHttpCode(HttpStatus.BAD_REQUEST, "已经存在关联的数据信息，无法删除该工厂！");
        qaFactoryService.removeById(factoryId);
        return ResponseWrap.<Void>instance().ok();
    }

}
