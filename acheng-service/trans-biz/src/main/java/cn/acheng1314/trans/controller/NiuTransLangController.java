package cn.acheng1314.trans.controller;

import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.trans.dto.*;
import cn.acheng1314.trans.entity.TransLangNiu;
import cn.acheng1314.trans.service.ITransLangNiuService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.SneakyThrows;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.util.CollectionUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@Api(tags = "小牛语言列表")
@RequestMapping("/lang/niu")
public class NiuTransLangController {

    @Autowired
    private ITransLangNiuService transLangNiuService;

    @SneakyThrows
    @ApiOperation(value = "添加小牛语言", httpMethod = "POST")
    @PostMapping("/add")
    @ResponseBody
    public ResponseWrap<Boolean> add(@Validated @RequestBody TransLangNiuDTO dto) {
        if (null != dto.getId()) {
            return ResponseWrap.<Boolean>instance().initHttpCode(HttpStatus.BAD_REQUEST, "添加失败,添加id应为空！");
        }

        return transLangNiuService.add(dto);

    }

    @SneakyThrows
    @ApiOperation(value = "修改小牛语言", httpMethod = "POST")
    @PostMapping("/update")
    @ResponseBody
    public ResponseWrap<Boolean> update(@Validated @RequestBody UpdateTransLangNiuDTO dto) {
        if (null == dto.getId()) {
            return ResponseWrap.<Boolean>instance().initHttpCode(HttpStatus.BAD_REQUEST, "修改失败,修改id不能为空！");
        }

        return transLangNiuService.update(dto);

    }

    @SneakyThrows
    @ApiOperation(value = "删除小牛语言列表", httpMethod = "POST")
    @PostMapping("/del")
    @ResponseBody
    public ResponseWrap<Boolean> del(@Validated @RequestBody DelNiuLangDTO dto) {
        if (CollectionUtils.isEmpty(dto.getIds())) {
            return ResponseWrap.<Boolean>instance().initHttpCode(HttpStatus.BAD_REQUEST, "删除语种失败，删除应有ID！");
        }
        return transLangNiuService.del(dto);


    }

    @ApiOperation(value = "语言小牛列表", httpMethod = "POST")
    @PostMapping("/page")
    @ResponseBody
    public ResponseWrap<PageVo<TransLangNiu>> listByPage(@Validated @RequestBody NiuLangPageDTO dto) {
        return transLangNiuService.getPageList(dto);
    }

}
