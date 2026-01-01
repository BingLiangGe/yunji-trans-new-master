package cn.acheng1314.trans.controller;

import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.trans.dto.*;
import cn.acheng1314.trans.entity.TransLangGoogle;
import cn.acheng1314.trans.service.ITransLangGoogleService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.SneakyThrows;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.util.CollectionUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@Api(tags = "google语言列表")
@RequestMapping("/lang/google")
public class GoogleTransLangController {

    @Autowired
    private ITransLangGoogleService transLangGoogleService;

    @SneakyThrows
    @ApiOperation(value = "添加google语言", httpMethod = "POST")
    @PostMapping("/add")
    @ResponseBody
    public ResponseWrap<Boolean> add(@Validated @RequestBody TransLangGoogleDTO dto) {
        if (null != dto.getId()) {
            return ResponseWrap.<Boolean>instance().initHttpCode(HttpStatus.BAD_REQUEST, "添加失败,添加id应为空！");
        }

        return transLangGoogleService.add(dto);

    }

    @SneakyThrows
    @ApiOperation(value = "修改google语言", httpMethod = "POST")
    @PostMapping("/update")
    @ResponseBody
    public ResponseWrap<Boolean> update(@Validated @RequestBody UpdateTransLangGoogleDTO dto) {
        if (null == dto.getId()) {
            return ResponseWrap.<Boolean>instance().initHttpCode(HttpStatus.BAD_REQUEST, "修改失败,修改id不能为空！");
        }

        return transLangGoogleService.update(dto);

    }

    @SneakyThrows
    @ApiOperation(value = "删除google语言列表", httpMethod = "POST")
    @PostMapping("/del")
    @ResponseBody
    public ResponseWrap<Boolean> del(@Validated @RequestBody DelGoogleLangDTO dto) {
        if (CollectionUtils.isEmpty(dto.getIds())) {
            return ResponseWrap.<Boolean>instance().initHttpCode(HttpStatus.BAD_REQUEST, "删除语种失败，删除应有ID！");
        }
        return transLangGoogleService.del(dto);


    }

    @ApiOperation(value = "语言google列表", httpMethod = "POST")
    @PostMapping("/page")
    @ResponseBody
    public ResponseWrap<PageVo<TransLangGoogle>> listByPage(@Validated @RequestBody GoogleLangPageDTO dto) {
        return transLangGoogleService.getPageList(dto);
    }

}
