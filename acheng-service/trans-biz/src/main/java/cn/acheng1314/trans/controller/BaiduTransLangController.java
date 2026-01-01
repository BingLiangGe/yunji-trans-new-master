package cn.acheng1314.trans.controller;

import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.trans.dto.*;
import cn.acheng1314.trans.entity.TransLangBaidu;
import cn.acheng1314.trans.service.ITransLangBaiduService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.SneakyThrows;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.util.CollectionUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@Api(tags = "百度语言列表")
@RequestMapping("/lang/baidu")
public class BaiduTransLangController {

    @Autowired
    private ITransLangBaiduService transLangBaiduService;

    @SneakyThrows
    @ApiOperation(value = "添加百度语言", httpMethod = "POST")
    @PostMapping("/add")
    @ResponseBody
    public ResponseWrap<Boolean> add(@Validated @RequestBody TransLangBaiduDTO dto) {
        if (null != dto.getId()) {
            return ResponseWrap.<Boolean>instance().initHttpCode(HttpStatus.BAD_REQUEST, "添加失败,添加默认配置id应为空！");
        }

        return transLangBaiduService.add(dto);

    }

    @SneakyThrows
    @ApiOperation(value = "修改百度语言", httpMethod = "POST")
    @PostMapping("/update")
    @ResponseBody
    public ResponseWrap<Boolean> update(@Validated @RequestBody UpdateTransLangBaiduDTO dto) {
        if (null == dto.getId()) {
            return ResponseWrap.<Boolean>instance().initHttpCode(HttpStatus.BAD_REQUEST, "修改失败,修改id不能为空！");
        }

        return transLangBaiduService.update(dto);

    }

    @SneakyThrows
    @ApiOperation(value = "删除百度语言列表", httpMethod = "POST")
    @PostMapping("/del")
    @ResponseBody
    public ResponseWrap<Boolean> del(@Validated @RequestBody DelBaiduLangDTO dto) {
        if (CollectionUtils.isEmpty(dto.getIds())) {
            return ResponseWrap.<Boolean>instance().initHttpCode(HttpStatus.BAD_REQUEST, "删除语种失败，删除应有ID！");
        }
        return transLangBaiduService.del(dto);


    }

    @ApiOperation(value = "语言百度列表", httpMethod = "POST")
    @PostMapping("/page")
    @ResponseBody
    public ResponseWrap<PageVo<TransLangBaidu>> listByPage(@Validated @RequestBody BaiduLangPageDTO dto) {
        return transLangBaiduService.getPageList(dto);
    }

}
