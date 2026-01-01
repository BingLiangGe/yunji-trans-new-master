package cn.acheng1314.im.controller;

import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.im.dto.OutGroupDTO;
import cn.acheng1314.im.handler.ship.GroupShipHandler;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 用户群聊关系控制器
 */
@RestController
@RequestMapping("userGroupShip")
public class UserGroupShipController {

    @Autowired
    private GroupShipHandler groupShipHandler;

    /**
     * 退出群聊
     *
     * @param dto
     * @return
     */
    @PostMapping("/outGroup")
    public ResponseWrap<Void> outGroup(@RequestBody OutGroupDTO dto) {
        groupShipHandler.outGroup(dto.getUserId(), dto.getGroupId());
        return ResponseWrap.<Void>instance().ok();
    }

    /**
     * 解散群聊
     *
     * @param dto
     * @return
     */
    @PostMapping("/dismissGroup")
    public ResponseWrap<Void> dismissGroup(@RequestBody OutGroupDTO dto) {
        groupShipHandler.dismissGroup(dto.getUserId(), dto.getGroupId());
        return ResponseWrap.<Void>instance().ok();
    }

}
