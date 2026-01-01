package cn.acheng1314.trans.controller;

import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.trans.entity.TransVipLevel;
import cn.acheng1314.trans.service.ITransVipLevelService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("trans/vip/level")
public class TransVipLevelController {

    @Autowired
    private ITransVipLevelService transVipLevelService;

    @PostMapping("list")
    public ResponseWrap<List<TransVipLevel>> list(){
        List<TransVipLevel> list = transVipLevelService.list();
        return ResponseWrap.<List<TransVipLevel>>instance().ok(list);
    }
}
