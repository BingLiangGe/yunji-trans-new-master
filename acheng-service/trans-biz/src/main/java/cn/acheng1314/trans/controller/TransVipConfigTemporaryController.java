package cn.acheng1314.trans.controller;

import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.trans.dto.VipConfigTemporaryPageDTO;
import cn.acheng1314.trans.service.ITransVipConfigTemporaryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("trans/vip/temporary")
public class TransVipConfigTemporaryController {

    @Autowired
    private ITransVipConfigTemporaryService transVipConfigTemporaryService;

    public ResponseWrap page(VipConfigTemporaryPageDTO dto){
        transVipConfigTemporaryService.pageList(dto);
        return null;
    }
}
