package cn.acheng1314.admin.controller;

import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.trans.dto.DelTransLangDTO;
import cn.acheng1314.trans.dto.LangPageDTO;
import cn.acheng1314.trans.dto.TransLangDTO;
import cn.acheng1314.trans.dto.UpdateTransLangDTO;
import cn.acheng1314.trans.entity.TransLang;
import cn.acheng1314.trans.feign.RemoteTransLangApi;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import lombok.SneakyThrows;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Api(tags = "语种")
@RestController
@RequestMapping("/lang")
@AllArgsConstructor
public class TransLangController {

    private final RemoteTransLangApi remoteTransLangApi;

    @SneakyThrows
    @ApiOperation(value = "添加语种", httpMethod = "POST")
    @PostMapping("/add")
    @ResponseBody
    public ResponseWrap<Boolean> add(@Validated @RequestBody TransLangDTO dto) {
        return remoteTransLangApi.add(dto);
    }

    @SneakyThrows
    @ApiOperation(value = "修改语种", httpMethod = "POST")
    @PostMapping("/update")
    @ResponseBody
    public ResponseWrap<Boolean> update(@Validated @RequestBody UpdateTransLangDTO dto) {
        return remoteTransLangApi.update(dto);
    }

    @SneakyThrows
    @ApiOperation(value = "删除语种", httpMethod = "POST")
    @PostMapping("/del")
    @ResponseBody
    public ResponseWrap<Boolean> del(@Validated @RequestBody DelTransLangDTO dto) {
        return remoteTransLangApi.del(dto);
    }


    @ApiOperation(value = "语种列表", httpMethod = "POST")
    @PostMapping("/page")
    @ResponseBody
    public ResponseWrap<PageVo<TransLang>> listByPage(@Validated @RequestBody LangPageDTO dto) {
        return remoteTransLangApi.listByPage(dto);
    }

    @GetMapping("/getAll")
    @ResponseBody
    public ResponseWrap<List<TransLang>> getAll(){
        return remoteTransLangApi.getAll();
    }

}
