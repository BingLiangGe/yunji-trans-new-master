package cn.acheng1314.trans.service;

import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.trans.dto.WSGroupModifyDTO;
import cn.acheng1314.trans.entity.WebSocketGroup;
import com.baomidou.mybatisplus.core.mapper.Mapper;
import com.baomidou.mybatisplus.extension.service.IService;

public interface IWebSocketGroupService extends IService<WebSocketGroup> {

    ResponseWrap<String> modify(WSGroupModifyDTO dto);
}
