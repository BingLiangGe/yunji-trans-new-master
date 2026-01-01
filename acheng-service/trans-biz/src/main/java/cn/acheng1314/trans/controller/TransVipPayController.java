package cn.acheng1314.trans.controller;

import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.trans.service.ITransVipPayRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("trans/vip/pay")
public class TransVipPayController {

    @Autowired
    private ITransVipPayRecordService transVipPayRecordService;

    @PostMapping("saveOrder")
    public ResponseWrap<Void> saveOrder(){
        transVipPayRecordService.save(null);
        return null;
    }
}
