package cn.acheng1314.trans.controller;

import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.trans.dto.*;
import cn.acheng1314.trans.entity.TransLangDefault;
import cn.acheng1314.trans.service.ITransLangDefaultService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.SneakyThrows;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.util.CollectionUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@Api(tags = "默认语种选择")
@RestController
@RequestMapping("/lang/default")
public class TransLangDefaultController {

    @Autowired
    private ITransLangDefaultService transLangDefaultService;

    @SneakyThrows
    @ApiOperation(value = "添加默认翻译平台", httpMethod = "POST")
    @PostMapping("/add")
    @ResponseBody
    public ResponseWrap<Boolean> add(@Validated @RequestBody TransLangDefaultDTO dto) {
        if (null != dto.getId()) {
            return ResponseWrap.<Boolean>instance().initHttpCode(HttpStatus.BAD_REQUEST, "添加失败,添加默认配置id应为空！");
        }
        return transLangDefaultService.add(dto);
    }

    @SneakyThrows
    @ApiOperation(value = "修改默认语种翻译平台", httpMethod = "POST")
    @PostMapping("/update")
    @ResponseBody
    public ResponseWrap<Boolean> update(@Validated @RequestBody UpdateTransLangDefaultDTO dto) {
        if (null == dto.getId()) {
            return ResponseWrap.<Boolean>instance().initHttpCode(HttpStatus.BAD_REQUEST, "修改失败,修改id不能为空！");
        }

        return transLangDefaultService.update(dto);

    }

    @SneakyThrows
    @ApiOperation(value = "删除语种默认平台", httpMethod = "POST")
    @PostMapping("/del")
    @ResponseBody
    public ResponseWrap<Boolean> del(@Validated @RequestBody DelTransLangDefaultDTO dto) {
        if (CollectionUtils.isEmpty(dto.getIds())) {
            return ResponseWrap.<Boolean>instance().initHttpCode(HttpStatus.BAD_REQUEST, "删除语种失败，删除默认配置应有ID！");
        }
        return transLangDefaultService.del(dto);
    }

    @ApiOperation(value = "语种默认平台列表", httpMethod = "POST")
    @PostMapping("/page")
    @ResponseBody
    public ResponseWrap<PageVo<TransLangDefault>> listByPage(@Validated @RequestBody LangDefaultPageDTO dto) {
        return transLangDefaultService.getPageList(dto);
    }

    @ApiOperation(value = "语种配置区域源语言到目标语言", httpMethod = "POST")
    @PostMapping("/getByfromIdAndToId")
    @ResponseBody
    public ResponseWrap<TransLangDefault> getFromIdAndToId(@Validated @RequestBody GetTransLangDefaultDTO dto) {
        return transLangDefaultService.getDefaultTransLang(dto.getFromLangId(), dto.getToLangId(), dto.getRegionCode());
    }
}
