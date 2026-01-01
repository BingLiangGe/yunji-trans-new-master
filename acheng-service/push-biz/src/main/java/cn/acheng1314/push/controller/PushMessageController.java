package cn.acheng1314.push.controller;

import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.push.google.compnent.GoogleBatchPushComponent;
import cn.acheng1314.push.google.model.GooglePushModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("push/message")
public class PushMessageController {

    @Autowired
    private GoogleBatchPushComponent googleBatchPushComponent;

    @RequestMapping("test")
    public ResponseWrap<Void> sendMessage(){
        GooglePushModel googlePushModel = new GooglePushModel();
        googleBatchPushComponent.addAndRun(googlePushModel);
        return ResponseWrap.<Void>instance().ok();
    }
}
