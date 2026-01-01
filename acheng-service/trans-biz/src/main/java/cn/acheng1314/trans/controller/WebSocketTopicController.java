package cn.acheng1314.trans.controller;

import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.trans.dto.WSTopicModifyDTO;
import cn.acheng1314.trans.dto.WebSocketTopicAddDTO;
import cn.acheng1314.trans.entity.WebSocketTopic;
import cn.acheng1314.trans.service.IWebSocketTopicService;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("ws/topic")
public class WebSocketTopicController {


    @Autowired
    private IWebSocketTopicService webSocketTopicService;


    @PostMapping("add")
    public ResponseWrap<String> addTopic(@RequestBody WebSocketTopicAddDTO dto) {
        WebSocketTopic topic = webSocketTopicService.getOne(Wrappers.<WebSocketTopic>lambdaQuery()
                .eq(WebSocketTopic::getTopic, dto.getTopic())
                .eq(WebSocketTopic::getGroupId, dto.getGroupId()));
        if (null == topic) {
            topic = new WebSocketTopic();
            topic.setDescription(dto.getDesc());
            topic.setGroupId(dto.getGroupId());
            topic.setTopic(dto.getTopic());
            webSocketTopicService.save(topic);
            return ResponseWrap.<String>instance().ok();
        }
        return ResponseWrap.<String>instance().initHttpCode(HttpStatus.BAD_REQUEST, String.format("%s已经存在", dto.getTopic()));
    }


    @PostMapping("list")
    public ResponseWrap<List<WebSocketTopic>> topicList() {
        return ResponseWrap.<WebSocketTopic>instance().list(webSocketTopicService.list());
    }


    @PostMapping("modify")
    public ResponseWrap<String> modify(WSTopicModifyDTO dto) {
        return webSocketTopicService.modify(dto);
    }
}
