package cn.acheng1314.trans.controller;

import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.trans.dto.*;
import cn.acheng1314.trans.entity.TransNoSupport;
import cn.acheng1314.trans.service.ITransNoSupportService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.SneakyThrows;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.util.CollectionUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@Api(tags = "区域不支持翻译类型")
@RequestMapping("/trans/nosupport")
public class NoSupportController {

    @Autowired
    private ITransNoSupportService transNoSupportService;

    @SneakyThrows
    @ApiOperation(value = "添加区域不支持翻译类型", httpMethod = "POST")
    @PostMapping("/add")
    @ResponseBody
    public ResponseWrap<Boolean> add(@Validated @RequestBody TransNoSupportDTO dto) {
        if (null != dto.getId()) {
            return ResponseWrap.<Boolean>instance().initHttpCode(HttpStatus.BAD_REQUEST, "添加失败,添加id应为空！");
        }

        return transNoSupportService.add(dto);

    }

    @SneakyThrows
    @ApiOperation(value = "修改区域不支持翻译类型", httpMethod = "POST")
    @PostMapping("/update")
    @ResponseBody
    public ResponseWrap<Boolean> update(@Validated @RequestBody UpdateTransNoSupportDTO dto) {
        if (null == dto.getId()) {
            return ResponseWrap.<Boolean>instance().initHttpCode(HttpStatus.BAD_REQUEST, "修改失败,修改id不能为空！");
        }

        return transNoSupportService.update(dto);

    }

    @SneakyThrows
    @ApiOperation(value = "删除区域不支技翻译类型", httpMethod = "POST")
    @PostMapping("/del")
    @ResponseBody
    public ResponseWrap<Boolean> del(@Validated @RequestBody DelNoSupportDTO dto) {
        if (CollectionUtils.isEmpty(dto.getIds())) {
            return ResponseWrap.<Boolean>instance().initHttpCode(HttpStatus.BAD_REQUEST, "删除失败，删除应有ID！");
        }
        return transNoSupportService.del(dto);


    }

    @ApiOperation(value = "区域不支技翻译类型列表", httpMethod = "POST")
    @PostMapping("/page")
    @ResponseBody
    public ResponseWrap<PageVo<TransNoSupport>> listByPage(@Validated @RequestBody NoSupportPageDTO dto) {
        return transNoSupportService.getPageList(dto);
    }

}
