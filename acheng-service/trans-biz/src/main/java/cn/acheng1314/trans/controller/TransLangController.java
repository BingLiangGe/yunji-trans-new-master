package cn.acheng1314.trans.controller;

import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.trans.dto.DelTransLangDTO;
import cn.acheng1314.trans.dto.LangPageDTO;
import cn.acheng1314.trans.dto.TransLangDTO;
import cn.acheng1314.trans.dto.UpdateTransLangDTO;
import cn.acheng1314.trans.entity.TransLang;
import cn.acheng1314.trans.service.ITransLangService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.SneakyThrows;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.util.CollectionUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Api(tags = "语种")
@RestController
@RequestMapping("/lang")
public class TransLangController {

    @Autowired
    private ITransLangService transLangService;

    @SneakyThrows
    @ApiOperation(value = "添加语种", httpMethod = "POST")
    @PostMapping("/add")
    @ResponseBody
    public ResponseWrap<Boolean> add(@Validated @RequestBody TransLangDTO dto) {
        if (null != dto.getId()) {
            return ResponseWrap.<Boolean>instance().initHttpCode(HttpStatus.BAD_REQUEST, "添加失败,添加语种应为空！");
        }

        Boolean addResult = transLangService.add(dto);
        if (addResult) {
            return ResponseWrap.<Boolean>instance().wrap(true, "添加语种成功！");
        }
        return ResponseWrap.<Boolean>instance().initHttpCode(HttpStatus.BAD_REQUEST, "添加语种失败！");

    }

    @SneakyThrows
    @ApiOperation(value = "修改语种", httpMethod = "POST")
    @PostMapping("/update")
    @ResponseBody
    public ResponseWrap<Boolean> update(@Validated @RequestBody UpdateTransLangDTO dto) {
        if (null == dto.getId()) {
            return ResponseWrap.<Boolean>instance().initHttpCode(HttpStatus.BAD_REQUEST, "修改失败,修改语种应为空！");
        }

        Boolean addResult = transLangService.updateLang(dto);
        if (addResult) {
            return ResponseWrap.<Boolean>instance().wrap(true, "修改语种成功！");
        }
        return ResponseWrap.<Boolean>instance().initHttpCode(HttpStatus.BAD_REQUEST, "修改语种失败！");

    }

    @SneakyThrows
    @ApiOperation(value = "删除语种", httpMethod = "POST")
    @PostMapping("/del")
    @ResponseBody
    public ResponseWrap<Boolean> del(@Validated @RequestBody DelTransLangDTO dto) {
        if (CollectionUtils.isEmpty(dto.getIds())) {
            return ResponseWrap.<Boolean>instance().initHttpCode(HttpStatus.BAD_REQUEST, "删除语种失败，删除语种应有ID！");
        }
        return transLangService.delLang(dto);
    }

    @ApiOperation(value = "语种列表", httpMethod = "POST")
    @PostMapping("/page")
    @ResponseBody
    public ResponseWrap<PageVo<TransLang>> listByPage(@Validated @RequestBody LangPageDTO dto) {
        return transLangService.getTransLangByPage(dto);
    }

    @ResponseBody
    @GetMapping("getAll")
    public ResponseWrap<List<TransLang>> getAll(){
        return ResponseWrap.<List<TransLang>>instance().wrap(transLangService.list(), "查询成功");
    }

}
