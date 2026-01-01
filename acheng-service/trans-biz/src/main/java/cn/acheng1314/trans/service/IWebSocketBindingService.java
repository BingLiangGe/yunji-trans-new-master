package cn.acheng1314.trans.service;

import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.trans.dto.WSBindingRemoveDTO;
import cn.acheng1314.trans.dto.WebSocketBindingAddDTO;
import cn.acheng1314.trans.dto.WSBindingQueryDTO;
import cn.acheng1314.trans.entity.WebSocketBinding;
import com.baomidou.mybatisplus.extension.service.IService;

public interface IWebSocketBindingService extends IService<WebSocketBinding> {

    ResponseWrap<String> bind(WebSocketBindingAddDTO dto);

    ResponseWrap<String> unBind(WSBindingRemoveDTO dto);

    WebSocketBinding getByServerCode(WSBindingQueryDTO dto);
}
