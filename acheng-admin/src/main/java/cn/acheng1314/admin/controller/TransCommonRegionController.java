package cn.acheng1314.admin.controller;

import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.trans.dto.TransCommonSystemDTO;
import cn.acheng1314.trans.feign.RemoteTransCommonRegionApi;
import cn.acheng1314.trans.tag.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 快捷用语
 */
@RestController
@RequestMapping("trans/common/region")
public class TransCommonRegionController {

    @Autowired
    private RemoteTransCommonRegionApi remoteTransCommonApi;

    @PostMapping("page")
    public ResponseWrap pageList(@Validated(PageQuery.class) @RequestBody TransCommonSystemDTO dto){
        return remoteTransCommonApi.page(dto);
    }

    @PostMapping("update")
    public ResponseWrap update(@Validated(Update.class) @RequestBody TransCommonSystemDTO dto){
        return remoteTransCommonApi.update(dto);
    }

    @PostMapping("add")
    public ResponseWrap add(@Validated(Add.class) @RequestBody TransCommonSystemDTO dto){
        return remoteTransCommonApi.add(dto);
    }

    @PostMapping("del")
    public ResponseWrap del(@Validated(Delete.class) @RequestBody TransCommonSystemDTO dto){
        return remoteTransCommonApi.del(dto);
    }
}
