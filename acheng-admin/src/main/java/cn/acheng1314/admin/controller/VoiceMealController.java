package cn.acheng1314.admin.controller;

import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.operator.dto.AddVoiceMealDTO;
import cn.acheng1314.operator.dto.DelVoiceMealDTO;
import cn.acheng1314.operator.dto.EditVoiceMealDTO;
import cn.acheng1314.operator.dto.VoiceMealPageDTO;
import cn.acheng1314.operator.feign.RemoteVoiceMealApi;
import cn.acheng1314.operator.vo.VoiceMealRespVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Api(tags = "语音套餐")
@RequestMapping("/voiceMeal")
public class VoiceMealController {

    @Autowired
    private RemoteVoiceMealApi remoteVoiceMealApi;

    @ApiOperation(value = "添加语音包套餐")
    @PostMapping("/add")
    public ResponseWrap add(@Validated @RequestBody AddVoiceMealDTO dto) {
        return remoteVoiceMealApi.add(dto);
    }

    @ApiOperation(value = "修改语音包套餐")
    @PostMapping("/edit")
    public ResponseWrap edit(@Validated @RequestBody EditVoiceMealDTO dto) {
        return remoteVoiceMealApi.edit(dto);
    }

    @ApiOperation(value = "删除语音包套餐")
    @PostMapping("/del")
    public ResponseWrap del(@Validated @RequestBody DelVoiceMealDTO dto) {
        return remoteVoiceMealApi.del(dto);
    }

    @ApiOperation(value = "分页查询语音包套餐列表")
    @PostMapping("/page")
    public ResponseWrap<PageVo<VoiceMealRespVO>> page(@Validated @RequestBody VoiceMealPageDTO dto) {
        return remoteVoiceMealApi.page(dto);
    }
}
