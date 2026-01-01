package cn.acheng1314.trans.service;

import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.trans.dto.WSTopicModifyDTO;
import cn.acheng1314.trans.entity.WebSocketTopic;
import com.baomidou.mybatisplus.extension.service.IService;

public interface IWebSocketTopicService extends IService<WebSocketTopic> {

    ResponseWrap<String> modify(WSTopicModifyDTO dto);
}
