package cn.acheng1314.trans.controller;

import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.trans.dto.TransCommonSystemDTO;
import cn.acheng1314.trans.service.ITransCommonSystemService;
import cn.acheng1314.trans.tag.Add;
import cn.acheng1314.trans.tag.Delete;
import cn.acheng1314.trans.tag.PageQuery;
import cn.acheng1314.trans.tag.Update;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 *
 */
@RestController
@RequestMapping("trans/common/system")
public class TransCommonSystemController {

    @Autowired
    private ITransCommonSystemService transCommonSystemService;

    /**
     * 分页查询
     * @param dto
     * @return
     */
    @PostMapping("page")
    public ResponseWrap page(@RequestBody @Validated(PageQuery.class) TransCommonSystemDTO dto){
        return transCommonSystemService.page(dto);
    }

    @PostMapping("add")
    public ResponseWrap add(@RequestBody @Validated(Add.class) TransCommonSystemDTO dto){
        return transCommonSystemService.add(dto);
    }

    @PostMapping("edit")
    public ResponseWrap edit(@RequestBody @Validated({Update.class}) TransCommonSystemDTO dto){
        return transCommonSystemService.edit(dto);
    }

    @PostMapping("del")
    public ResponseWrap delete(@RequestBody @Validated({Delete.class}) TransCommonSystemDTO dto){
        return transCommonSystemService.delete(dto);
    }
}
