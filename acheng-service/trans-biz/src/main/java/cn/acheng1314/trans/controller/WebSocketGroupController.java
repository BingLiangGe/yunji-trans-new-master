package cn.acheng1314.trans.controller;

import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.trans.dto.WSGroupModifyDTO;
import cn.acheng1314.trans.dto.WebSocketGroupAddDTO;
import cn.acheng1314.trans.entity.WebSocketGroup;
import cn.acheng1314.trans.service.IWebSocketGroupService;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("ws/group")
public class WebSocketGroupController {


    @Autowired
    private IWebSocketGroupService webSocketGroupService;


    @PostMapping("list")
    public ResponseWrap<List<WebSocketGroup>> groupList() {
        return ResponseWrap.<List<WebSocketGroup>>instance().ok(webSocketGroupService.list());
    }


    @PostMapping("add")
    public ResponseWrap<String> addGroup(@RequestBody WebSocketGroupAddDTO dto) {
        WebSocketGroup webSocketGroup = webSocketGroupService.getOne(Wrappers.<WebSocketGroup>lambdaQuery().eq(WebSocketGroup::getGroupCode, dto.getGroup()));
        if (null == webSocketGroup) {
            webSocketGroup = new WebSocketGroup();
            webSocketGroup.setGroupCode(dto.getGroup());
            webSocketGroup.setDescription(dto.getDesc());
            webSocketGroupService.save(webSocketGroup);
            return ResponseWrap.<String>instance().ok();
        }
        return ResponseWrap.<String>instance().initHttpCode(HttpStatus.BAD_REQUEST, String.format("%s已经存在", dto.getGroup()));
    }

    @PostMapping("modify")
    public ResponseWrap<String> modify(@RequestBody WSGroupModifyDTO dto) {
        return webSocketGroupService.modify(dto);
    }
}
