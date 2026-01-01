package cn.acheng1314.trans.service.impl;

import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.trans.dto.WSGroupModifyDTO;
import cn.acheng1314.trans.entity.WebSocketBinding;
import cn.acheng1314.trans.entity.WebSocketGroup;
import cn.acheng1314.trans.mapper.WebSocketGroupMapper;
import cn.acheng1314.trans.service.IWebSocketBindingService;
import cn.acheng1314.trans.service.IWebSocketGroupService;
import cn.acheng1314.trans.service.IWebSocketTopicService;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service("webSocketGroupService")
public class WebSocketGroupServiceImpl extends ServiceImpl<WebSocketGroupMapper, WebSocketGroup> implements IWebSocketGroupService {

    @Autowired
    private IWebSocketTopicService webSocketTopicService;


    @Autowired
    private IWebSocketBindingService webSocketBindingService;

    @Transactional
    @Override
    public ResponseWrap<String> modify(WSGroupModifyDTO dto) {
        List<WebSocketBinding> list = webSocketBindingService.list(Wrappers.<WebSocketBinding>lambdaQuery().eq(WebSocketBinding::getGroupCode, dto.getId()));
        if (CollectionUtils.isNotEmpty(list)){
            for (WebSocketBinding webSocketBinding : list) {
                webSocketBinding.setGroupCode(dto.getGroup());
            }
            webSocketBindingService.updateBatchById(list);
        }
        updateById(dto.getWSGroup());
        return ResponseWrap.<String>instance().ok();
    }

}


