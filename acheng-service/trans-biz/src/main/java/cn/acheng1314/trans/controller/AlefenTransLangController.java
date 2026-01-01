package cn.acheng1314.trans.controller;

import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.trans.dto.*;
import cn.acheng1314.trans.entity.TransLangAlefen;
import cn.acheng1314.trans.service.ITransLangAlefenService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.SneakyThrows;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.util.CollectionUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@Api(tags = "Alefen语言列表")
@RequestMapping("/lang/alefen")
public class AlefenTransLangController {

    @Autowired
    private ITransLangAlefenService transLangAlefenService;

    @SneakyThrows
    @ApiOperation(value = "添加Alefen语言", httpMethod = "POST")
    @PostMapping("/add")
    @ResponseBody
    public ResponseWrap<Boolean> add(@Validated @RequestBody TransLangAlefenDTO dto) {
        if (null != dto.getId()) {
            return ResponseWrap.<Boolean>instance().initHttpCode(HttpStatus.BAD_REQUEST, "添加失败,添加默认配置id应为空！");
        }

        return transLangAlefenService.add(dto);

    }

    @SneakyThrows
    @ApiOperation(value = "修改alefen语言", httpMethod = "POST")
    @PostMapping("/update")
    @ResponseBody
    public ResponseWrap<Boolean> update(@Validated @RequestBody UpdateTransLangAlefenDTO dto) {
        if (null == dto.getId()) {
            return ResponseWrap.<Boolean>instance().initHttpCode(HttpStatus.BAD_REQUEST, "修改失败,修改id不能为空！");
        }

        return transLangAlefenService.update(dto);

    }

    @SneakyThrows
    @ApiOperation(value = "删除alefen平台", httpMethod = "POST")
    @PostMapping("/del")
    @ResponseBody
    public ResponseWrap<Boolean> del(@Validated @RequestBody DelAlefenLangDTO dto) {
        if (CollectionUtils.isEmpty(dto.getIds())) {
            return ResponseWrap.<Boolean>instance().initHttpCode(HttpStatus.BAD_REQUEST, "删除语种失败，删除应有ID！");
        }
        return transLangAlefenService.del(dto);


    }

    @ApiOperation(value = "语种alefen列表", httpMethod = "POST")
    @PostMapping("/page")
    @ResponseBody
    public ResponseWrap<PageVo<TransLangAlefen>> listByPage(@Validated @RequestBody AlefenLangPageDTO dto) {
        return transLangAlefenService.getPageList(dto);
    }

}
