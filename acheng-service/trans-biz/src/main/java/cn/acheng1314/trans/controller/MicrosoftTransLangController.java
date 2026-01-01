package cn.acheng1314.trans.controller;

import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.trans.dto.*;
import cn.acheng1314.trans.entity.TransLangMicrosoft;
import cn.acheng1314.trans.service.ITransLangMicrosoftService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.SneakyThrows;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.util.CollectionUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@Api(tags = "微软语言列表")
@RequestMapping("/lang/microsoft")
public class MicrosoftTransLangController {

    @Autowired
    private ITransLangMicrosoftService transLangMicrosoftService;

    @SneakyThrows
    @ApiOperation(value = "添加微软语言", httpMethod = "POST")
    @PostMapping("/add")
    @ResponseBody
    public ResponseWrap<Boolean> add(@Validated @RequestBody TransLangMicrosoftDTO dto) {
        if (null != dto.getId()) {
            return ResponseWrap.<Boolean>instance().initHttpCode(HttpStatus.BAD_REQUEST, "添加失败,添加id应为空！");
        }

        return transLangMicrosoftService.add(dto);

    }

    @SneakyThrows
    @ApiOperation(value = "修改微软语言", httpMethod = "POST")
    @PostMapping("/update")
    @ResponseBody
    public ResponseWrap<Boolean> update(@Validated @RequestBody UpdateTransLangMicrosoftDTO dto) {
        if (null == dto.getId()) {
            return ResponseWrap.<Boolean>instance().initHttpCode(HttpStatus.BAD_REQUEST, "修改失败,修改id不能为空！");
        }

        return transLangMicrosoftService.update(dto);

    }

    @SneakyThrows
    @ApiOperation(value = "删除微软语言列表", httpMethod = "POST")
    @PostMapping("/del")
    @ResponseBody
    public ResponseWrap<Boolean> del(@Validated @RequestBody DelMicrosoftLangDTO dto) {
        if (CollectionUtils.isEmpty(dto.getIds())) {
            return ResponseWrap.<Boolean>instance().initHttpCode(HttpStatus.BAD_REQUEST, "删除语种失败，删除应有ID！");
        }
        return transLangMicrosoftService.del(dto);


    }

    @ApiOperation(value = "语言微软列表", httpMethod = "POST")
    @PostMapping("/page")
    @ResponseBody
    public ResponseWrap<PageVo<TransLangMicrosoft>> listByPage(@Validated @RequestBody MicrosoftLangPageDTO dto) {
        return transLangMicrosoftService.getPageList(dto);
    }

}
