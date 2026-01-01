package cn.acheng1314.admin.controller;

import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.operator.dto.ActivityDetailPageDTO;
import cn.acheng1314.operator.dto.AddActivityDetailDTO;
import cn.acheng1314.operator.feign.RemoteActivityApi;
import cn.acheng1314.operator.vo.ActivityDetaiInfoVO;
import cn.acheng1314.operator.vo.EditStatusVO;
import com.baomidou.mybatisplus.core.metadata.IPage;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Api(tags = "运营活动查询")
@RequestMapping("/activity/detail")
@AllArgsConstructor
public class ActivityDetailInfoController {

    @Autowired
    private RemoteActivityApi remoteActivityApi;

    @ApiOperation(value = "添加活动信息")
    @PostMapping("/add")
    public ResponseWrap add(@Validated @RequestBody AddActivityDetailDTO dto) {
        return remoteActivityApi.add(dto);
    }

    @ApiOperation(value = "启用/禁用活动")
    @PostMapping("/editStatus")
    public ResponseWrap editStatus(@Validated @RequestBody EditStatusVO dto) {
        return remoteActivityApi.editStatus(dto);
    }

    @ApiOperation(value = "分页查询活动信息")
    @PostMapping("/page")
    public ResponseWrap<PageVo<ActivityDetaiInfoVO>> page(@Validated @RequestBody ActivityDetailPageDTO dto) {
        return remoteActivityApi.page(dto);
    }
}
