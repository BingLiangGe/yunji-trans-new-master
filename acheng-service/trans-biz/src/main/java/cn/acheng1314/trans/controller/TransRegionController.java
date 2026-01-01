package cn.acheng1314.trans.controller;

import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.trans.dto.*;
import cn.acheng1314.trans.entity.TransRegion;
import cn.acheng1314.trans.service.ITransRegionService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.SneakyThrows;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.util.CollectionUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@Api(tags = "语言区域")
@RestController
@RequestMapping("/lang/region")
public class TransRegionController {
    @Autowired
    private ITransRegionService transRegionService;

    @SneakyThrows
    @ApiOperation(value = "添加区域", httpMethod = "POST")
    @PostMapping("/add")
    @ResponseBody
    public ResponseWrap<Boolean> add(@Validated @RequestBody TransRegionDTO dto) {
        if (null != dto.getId()) {
            return ResponseWrap.<Boolean>instance().initHttpCode(HttpStatus.BAD_REQUEST, "添加失败,id应为空！");
        }
        return transRegionService.add(dto);
    }

    @SneakyThrows
    @ApiOperation(value = "修改区域", httpMethod = "POST")
    @PostMapping("/update")
    @ResponseBody
    public ResponseWrap<Boolean> update(@Validated @RequestBody UpdateTransRegionDTO dto) {
        if (null == dto.getId()) {
            return ResponseWrap.<Boolean>instance().initHttpCode(HttpStatus.BAD_REQUEST, "修改失败,id不能为空！");
        }

        return transRegionService.update(dto);

    }

    @SneakyThrows
    @ApiOperation(value = "删除区域", httpMethod = "POST")
    @PostMapping("/del")
    @ResponseBody
    public ResponseWrap<Boolean> del(@Validated @RequestBody DelTransRegionDTO dto) {
        if (CollectionUtils.isEmpty(dto.getIds())) {
            return ResponseWrap.<Boolean>instance().initHttpCode(HttpStatus.BAD_REQUEST, "删除失败，删除应有ID！");
        }
        return transRegionService.del(dto);


    }

    @ApiOperation(value = "区域列表", httpMethod = "POST")
    @PostMapping("/page")
    @ResponseBody
    public ResponseWrap<PageVo<TransRegion>> listByPage(@Validated @RequestBody TransRegionPageDTO dto) {
        return transRegionService.getPageList(dto);
    }

}
