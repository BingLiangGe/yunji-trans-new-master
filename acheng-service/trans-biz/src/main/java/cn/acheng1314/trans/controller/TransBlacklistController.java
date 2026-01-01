package cn.acheng1314.trans.controller;

import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.trans.dto.AddTransBlacklist;
import cn.acheng1314.trans.dto.DelTransBlacklistDTO;
import cn.acheng1314.trans.dto.TransBlacklistPageDTO;
import cn.acheng1314.trans.dto.UpdateTransBlacklist;
import cn.acheng1314.trans.entity.TransBlacklist;
import cn.acheng1314.trans.service.ITransBlacklistService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.SneakyThrows;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.util.CollectionUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * @author fangjiawen
 * @date 2020/4/14 10:29
 * @Description:
 */
@Api(tags = "黑名单")
@RestController
@RequestMapping("/blacklist")
public class TransBlacklistController {


    @Autowired
    private ITransBlacklistService transBlacklistService;

    @SneakyThrows
    @ApiOperation(value = "添加黑名单")
    @PostMapping("/add")
    @ResponseBody
    public ResponseWrap<TransBlacklist> add(@Validated @RequestBody AddTransBlacklist dto) {
        return transBlacklistService.addBlacklist(dto);

    }

    @SneakyThrows
    @ApiOperation(value = "删除黑名单")
    @PostMapping("/del")
    @ResponseBody
    public ResponseWrap<Boolean> del(@Validated @RequestBody DelTransBlacklistDTO dto) {
        if (CollectionUtils.isEmpty(dto.getBlacklistIds())) {
            return ResponseWrap.<Boolean>instance().initHttpCode(HttpStatus.BAD_REQUEST, "删除失败，删除黑名单应有ID！");
        }
        return transBlacklistService.delByIds(dto);
    }


    @ApiOperation(value = "更新黑名单")
    @PostMapping("/update")
    @ResponseBody
    public ResponseWrap<TransBlacklist> update(@Validated @RequestBody UpdateTransBlacklist dto) {
        return transBlacklistService.updateByIdAndIsLock(dto);
    }

    @PostMapping("/page")
    @ApiOperation(value = "分页查询黑名单信息")
    public ResponseWrap<PageVo<TransBlacklist>> page(@Validated @RequestBody TransBlacklistPageDTO dto) {
        return transBlacklistService.findPage(dto);
    }

}
