package cn.acheng1314.trans.controller;

import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.trans.entity.TransQuickConfig;
import cn.acheng1314.trans.service.TransQuickConfigService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * @author snh
 * @description: TODO
 * @date 2022/4/15
 */
@RequestMapping("/trans")
@RestController
public class TransQuickController {

    @Autowired
    private TransQuickConfigService transQuickConfigService;

    @GetMapping("/support/quick")
    public ResponseWrap<List<TransQuickConfig>> supportQuick(){
        return ResponseWrap.<List<TransQuickConfig>>instance().wrap(transQuickConfigService.selectAll(),"成功");
    }

}
