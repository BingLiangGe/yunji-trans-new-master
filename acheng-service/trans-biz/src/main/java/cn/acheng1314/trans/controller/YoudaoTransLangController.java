package cn.acheng1314.trans.controller;

import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.trans.dto.DelYoudaoLangDTO;
import cn.acheng1314.trans.dto.TransLangYoudaoDTO;
import cn.acheng1314.trans.dto.UpdateTransLangYoudaoDTO;
import cn.acheng1314.trans.dto.YoudaoLangPageDTO;
import cn.acheng1314.trans.entity.TransLangYoudao;
import cn.acheng1314.trans.service.ITransLangYoudaoService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.SneakyThrows;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.util.CollectionUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@Api(tags = "有道语言列表")
@RequestMapping("/lang/youdao")
public class YoudaoTransLangController {

    @Autowired
    private ITransLangYoudaoService transLangYoudaoService;

    @SneakyThrows
    @ApiOperation(value = "添加有道语言", httpMethod = "POST")
    @PostMapping("/add")
    @ResponseBody
    public ResponseWrap<Boolean> add(@Validated @RequestBody TransLangYoudaoDTO dto) {
        if (null != dto.getId()) {
            return ResponseWrap.<Boolean>instance().initHttpCode(HttpStatus.BAD_REQUEST, "添加失败,添加id应为空！");
        }

        return transLangYoudaoService.add(dto);

    }

    @SneakyThrows
    @ApiOperation(value = "修改有道语言", httpMethod = "POST")
    @PostMapping("/update")
    @ResponseBody
    public ResponseWrap<Boolean> update(@Validated @RequestBody UpdateTransLangYoudaoDTO dto) {
        if (null == dto.getId()) {
            return ResponseWrap.<Boolean>instance().initHttpCode(HttpStatus.BAD_REQUEST, "修改失败,修改id不能为空！");
        }

        return transLangYoudaoService.update(dto);

    }

    @SneakyThrows
    @ApiOperation(value = "删除有道语言列表", httpMethod = "POST")
    @PostMapping("/del")
    @ResponseBody
    public ResponseWrap<Boolean> del(@Validated @RequestBody DelYoudaoLangDTO dto) {
        if (CollectionUtils.isEmpty(dto.getIds())) {
            return ResponseWrap.<Boolean>instance().initHttpCode(HttpStatus.BAD_REQUEST, "删除语种失败，删除应有ID！");
        }
        return transLangYoudaoService.del(dto);


    }

    @ApiOperation(value = "语言有道列表", httpMethod = "POST")
    @PostMapping("/page")
    @ResponseBody
    public ResponseWrap<PageVo<TransLangYoudao>> listByPage(@Validated @RequestBody YoudaoLangPageDTO dto) {
        return transLangYoudaoService.getPageList(dto);
    }

}
