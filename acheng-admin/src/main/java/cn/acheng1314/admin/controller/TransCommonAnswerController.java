package cn.acheng1314.admin.controller;

import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.trans.dto.TransCommonAnswerAddDTO;
import cn.acheng1314.trans.dto.TransCommonAnswerDeleteDTO;
import cn.acheng1314.trans.dto.TransCommonAnswerListDTO;
import cn.acheng1314.trans.dto.TransCommonAnswerUpdateDTO;
import cn.acheng1314.trans.feign.RemoteTransCommonAnswerApi;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 常用问答回答
 */
@RequestMapping("trans/common/answer")
@RestController
public class TransCommonAnswerController {

    @Autowired
    private RemoteTransCommonAnswerApi remoteTransCommonAnswerApi;

    @PostMapping("update")
    public ResponseWrap update(@RequestBody @Validated TransCommonAnswerUpdateDTO dto){
        return remoteTransCommonAnswerApi.update(dto);
    }
    @PostMapping("add")
    public ResponseWrap add(@RequestBody @Validated TransCommonAnswerAddDTO dto){
        return remoteTransCommonAnswerApi.add(dto);
    }

    @PostMapping("delete")
    public ResponseWrap delete(@RequestBody @Validated TransCommonAnswerDeleteDTO dto){
        return remoteTransCommonAnswerApi.delete(dto);
    }

    @PostMapping("list")
    public ResponseWrap list(@RequestBody @Validated TransCommonAnswerListDTO dto){
        return remoteTransCommonAnswerApi.list(dto);
    }
}
