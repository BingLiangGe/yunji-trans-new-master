package cn.acheng1314.admin.controller;

import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.operator.dto.AddSkydriveMealDTO;
import cn.acheng1314.operator.dto.DelSkydriveMealDTO;
import cn.acheng1314.operator.dto.EditSkydriveMealDTO;
import cn.acheng1314.operator.dto.SkydriveMealPageDTO;
import cn.acheng1314.operator.feign.RemoteSkydriveMealApi;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Api(tags = "网盘套餐")
@RequestMapping("/skydriveMeal")
public class SkydriveMealController {
    @Autowired
    private RemoteSkydriveMealApi remoteSkydriveMealApi;

    @ApiOperation(value = "添加网盘套餐")
    @PostMapping("/add")
    public ResponseWrap add(@Validated @RequestBody AddSkydriveMealDTO dto) {
        return remoteSkydriveMealApi.add(dto);
    }

    @ApiOperation(value = "修改网盘套餐")
    @PostMapping("/edit")
    public ResponseWrap edit(@Validated @RequestBody EditSkydriveMealDTO dto) {
        return remoteSkydriveMealApi.edit(dto);
    }

    @ApiOperation(value = "删除网盘套餐")
    @PostMapping("/del")
    public ResponseWrap del(@Validated @RequestBody DelSkydriveMealDTO dto) {
        return remoteSkydriveMealApi.del(dto);
    }

    @ApiOperation(value = "分页查询网盘套餐列表")
    @PostMapping("/page")
    public ResponseWrap page(@Validated @RequestBody SkydriveMealPageDTO dto) {
        return remoteSkydriveMealApi.page(dto);
    }


}
