package cn.acheng1314.admin.controller;

import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.trans.dto.AddTransBlacklist;
import cn.acheng1314.trans.dto.DelTransBlacklistDTO;
import cn.acheng1314.trans.dto.TransBlacklistPageDTO;
import cn.acheng1314.trans.dto.UpdateTransBlacklist;
import cn.acheng1314.trans.entity.TransBlacklist;
import cn.acheng1314.trans.feign.RemoteTransBlacklistApi;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @Author: JiaWen_Fang
 * @Description: IP黑名单查询
 * @Date: 2020/4/16 15:50
 * @Modified By:
 */
@Api(tags = "黑名单")
@RestController
@RequestMapping("/blacklist")
@AllArgsConstructor
public class TransBlacklistController {

    private RemoteTransBlacklistApi remoteTransBlacklistApi;

    @PostMapping("/add")
    @ApiOperation(value = "添加黑名单")
    public ResponseWrap<TransBlacklist> add(@Validated @RequestBody AddTransBlacklist dto) {
        return remoteTransBlacklistApi.add(dto);
    }

    @PostMapping("/del")
    @ApiOperation(value = "删除黑名单")
    public ResponseWrap<Boolean> del(@Validated @RequestBody DelTransBlacklistDTO dto) {
        return remoteTransBlacklistApi.del(dto);
    }

    @PostMapping("/update")
    @ApiOperation(value = "更新黑名单")
    public ResponseWrap<Boolean> update(@Validated @RequestBody UpdateTransBlacklist dto) {
        return remoteTransBlacklistApi.update(dto);
    }

    @PostMapping("/page")
    @ApiOperation(value = "分页查询黑名单信息")
    public ResponseWrap<PageVo<TransBlacklist>> page(@Validated @RequestBody TransBlacklistPageDTO dto) {
        return remoteTransBlacklistApi.page(dto);
    }

}
