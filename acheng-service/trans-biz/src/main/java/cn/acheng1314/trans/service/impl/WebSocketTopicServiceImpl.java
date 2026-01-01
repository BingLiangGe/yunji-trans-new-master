package cn.acheng1314.trans.service.impl;

import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.trans.dto.WSTopicModifyDTO;
import cn.acheng1314.trans.entity.WebSocketBinding;
import cn.acheng1314.trans.entity.WebSocketTopic;
import cn.acheng1314.trans.mapper.WebSocketTopicMapper;
import cn.acheng1314.trans.service.IWebSocketBindingService;
import cn.acheng1314.trans.service.IWebSocketTopicService;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service("webSocketTopicService")
public class WebSocketTopicServiceImpl extends ServiceImpl<WebSocketTopicMapper, WebSocketTopic> implements IWebSocketTopicService {

    @Autowired
    private IWebSocketBindingService webSocketBindingService;

    @Transactional
    @Override
    public ResponseWrap<String> modify(WSTopicModifyDTO dto) {
        List<WebSocketBinding> list =
                webSocketBindingService.list(Wrappers.<WebSocketBinding>lambdaQuery().eq(WebSocketBinding::getTopic, dto.getTopic()));
        if (CollectionUtils.isNotEmpty(list)){
            for (WebSocketBinding webSocketBinding : list) {
                webSocketBinding.setTopic(dto.getTopic());
            }
            webSocketBindingService.updateBatchById(list);
        }
        this.updateById(dto.getWSTopic());
        return ResponseWrap.<String>instance().ok();
    }
}
