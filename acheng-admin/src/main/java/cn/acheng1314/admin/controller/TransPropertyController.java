package cn.acheng1314.admin.controller;

import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.trans.dto.*;
import cn.acheng1314.trans.entity.TransProperty;
import cn.acheng1314.trans.feign.RemotePropertyApi;
import cn.acheng1314.trans.vo.TransPropertyVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import lombok.SneakyThrows;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;


/**
 * @author yunji01
 */
@AllArgsConstructor
@RestController
@Api(tags = "服务源配置")
@RequestMapping("/trans/property")
public class TransPropertyController {

    private final RemotePropertyApi remotePropertyApi;

    @SneakyThrows
    @ApiOperation(value = "添加服务源属性", httpMethod = "POST")
    @PostMapping("/add")
    @ResponseBody
    public ResponseWrap<String> add(@Validated @RequestBody TransPropertyDTO dto) {
        return remotePropertyApi.add(dto);
    }

    @SneakyThrows
    @ApiOperation(value = "修改服务源属性", httpMethod = "POST")
    @PostMapping("/update")
    @ResponseBody
    public ResponseWrap<String> update(@Validated @RequestBody TransPropertyDTO dto) {
        return remotePropertyApi.update(dto);
    }

    @SneakyThrows
    @ApiOperation(value = "删除服务源属性", httpMethod = "POST")
    @PostMapping("/del")
    @ResponseBody
    public ResponseWrap<String> del(@Validated @RequestBody DelTransPropertyDTO dto) {
        return remotePropertyApi.del(dto);
    }

    @ApiOperation(value = "服务源属性列表", httpMethod = "POST")
    @PostMapping("/page")
    @ResponseBody
    public ResponseWrap<PageVo<TransPropertyVO>> listByPage(@Validated @RequestBody TransPropertyPageDTO dto) {
        return remotePropertyApi.listByPage(dto);
    }

    @ApiOperation(value = "获取服务源属性字段", httpMethod = "POST")
    @PostMapping("/getField")
    @ResponseBody
    public ResponseWrap<List<String>> getField(@Validated @RequestBody GetTransPropertyDTO dto) {
        return remotePropertyApi.getField(dto);
    }

    @ApiOperation(value = "根据ID获取详情", httpMethod = "POST")
    @PostMapping("/getById")
    @ResponseBody
    public ResponseWrap<TransProperty> getById(@Validated @RequestBody GetTransPropertyDTO dto) {
        return remotePropertyApi.getById(dto);
    }

}
