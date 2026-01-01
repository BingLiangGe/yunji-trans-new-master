package cn.acheng1314.im.controller;

import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.im.dto.AddGroupDTO;
import cn.acheng1314.im.dto.TransferableGroupDTO;
import cn.acheng1314.im.handler.ship.GroupShipHandler;
import cn.acheng1314.im.vo.GroupListVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 用户群聊控制器
 */
@RestController
@RequestMapping("groupInfo")
public class GroupInfoController {

    @Autowired
    private GroupShipHandler groupShipHandler;

    /**
     * 获取群聊列表
     *
     * @param userId 用户id
     * @return
     */
    @GetMapping("/groupList/{userId}")
    public ResponseWrap<List<GroupListVO>> groupList(@PathVariable("userId") String userId) {
        return ResponseWrap.<List<GroupListVO>>instance().wrap(groupShipHandler.groupList(userId), "查询成功");
    }

    /**
     * 创建群
     *
     * @param dto
     * @return
     */
    @PostMapping("/addGroup")
    public ResponseWrap<Void> groupList(@RequestBody AddGroupDTO dto) {
        groupShipHandler.addGroup(dto);
        return ResponseWrap.<Void>instance().ok();
    }

    /**
     * 转让群
     *
     * @param dto
     * @return
     */
    @PostMapping("/transferableGroup")
    public ResponseWrap<Void> transferableGroup(@RequestBody TransferableGroupDTO dto) {
        groupShipHandler.transferableGroup(dto);
        return ResponseWrap.<Void>instance().ok();
    }

}
