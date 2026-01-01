package cn.acheng1314.app.controller;

import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.trans.feign.RemoteTransApi;
import cn.acheng1314.trans.vo.AllSupportLangVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("trans")
public class TransController {

    @Autowired
    private RemoteTransApi remoteTransApi;

    @GetMapping("/getWangYouSupport")
    public ResponseWrap<List<AllSupportLangVO>> getWangYouSupport(){
        return remoteTransApi.getWangYouSupport();
    }

}
