package cn.acheng1314.trans.controller;

import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.trans.dto.TransCommonSystemDTO;
import cn.acheng1314.trans.service.ITransCommonRegionService;
import cn.acheng1314.trans.tag.*;
import lombok.SneakyThrows;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 快捷用语
 */
@RestController
@RequestMapping("trans/common/region")
public class TransCommonRegionController {

    @Autowired
    private ITransCommonRegionService transCommonService;

    @PostMapping("list")
    public ResponseWrap list(@Validated(Query.class) @RequestBody TransCommonSystemDTO dto){
        return transCommonService.list(dto);
    }

    @PostMapping("page")
    public ResponseWrap page(@Validated(PageQuery.class) @RequestBody TransCommonSystemDTO dto){
        return transCommonService.pageList(dto);
    }

    @SneakyThrows
    @PostMapping("update")
    public ResponseWrap update(@Validated(Update.class) @RequestBody TransCommonSystemDTO dto){
        return transCommonService.update(dto);
    }

    @SneakyThrows
    @PostMapping("add")
    public ResponseWrap add(@Validated({Add.class}) @RequestBody TransCommonSystemDTO dto){
        return transCommonService.add(dto);
    }

    @SneakyThrows
    @PostMapping("del")
    public ResponseWrap del(@Validated(Delete.class) @RequestBody TransCommonSystemDTO dto){
        return transCommonService.del(dto);
    }

}