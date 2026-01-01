package cn.acheng1314.device.controller;

import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.trans.dto.TransCorrectionRecordAddDTO;
import cn.acheng1314.trans.feign.RemoteTransCorrectionRecordApi;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("trans/correction")
public class TransCorrectionController {

    @Autowired
    private RemoteTransCorrectionRecordApi remoteTransCorrectionRecordApi;

    @PostMapping("add")
    public ResponseWrap<Boolean> add(@Validated @RequestBody TransCorrectionRecordAddDTO dto){
        return remoteTransCorrectionRecordApi.add(dto);
    }

}
