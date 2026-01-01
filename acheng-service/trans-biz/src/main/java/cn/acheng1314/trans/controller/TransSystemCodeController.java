package cn.acheng1314.trans.controller;

import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.trans.entity.TransSystemCode;
import cn.acheng1314.trans.service.ITransSystemCodeService;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("trans/system/code")
public class TransSystemCodeController {

    @Autowired
    private ITransSystemCodeService transSystemCodeService;

    @GetMapping("getByCode/{sysCode}")
    public ResponseWrap<TransSystemCode> getByCode(@PathVariable("sysCode") String sysCode){
        TransSystemCode serviceCode = transSystemCodeService.getOne(Wrappers.<TransSystemCode>lambdaQuery().eq(TransSystemCode::getServiceCode, sysCode));
        return ResponseWrap.<TransSystemCode>instance().ok(serviceCode);
    }
}
