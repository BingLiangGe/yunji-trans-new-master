package cn.acheng1314.im.controller;

import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.im.dto.*;
import cn.acheng1314.im.entity.ApplyRecord;
import cn.acheng1314.im.entity.GroupInfo;
import cn.acheng1314.im.entity.UserExtInfo;
import cn.acheng1314.im.entity.UserInfo;
import cn.acheng1314.im.enums.EventTypeEnum;
import cn.acheng1314.im.handler.apply.FriendApplyHandler;
import cn.acheng1314.im.handler.apply.GroupApplyHandler;
import cn.acheng1314.im.handler.ship.GroupShipHandler;
import cn.acheng1314.im.handler.ship.FriendShipHandler;
import cn.acheng1314.im.service.IApplyRecordService;
import cn.acheng1314.im.service.IGroupInfoService;
import cn.acheng1314.im.service.IUserExtInfoService;
import cn.acheng1314.im.service.IUserInfoService;
import cn.acheng1314.im.vo.GroupInfoVO;
import cn.acheng1314.im.vo.UserInfoFriendVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 好友申请控制器
 */
@RestController
@RequestMapping("applyRecord")
public class ApplyRecordController {

    @Autowired
    private IApplyRecordService applyRecordService;

    @Autowired
    private FriendApplyHandler friendApplyHandler;

    @Autowired
    private GroupApplyHandler groupApplyHandler;

    @Autowired
    private FriendShipHandler friendShipHandler;

    @Autowired
    private IUserInfoService userInfoService;

    @Autowired
    private IGroupInfoService groupInfoService;

    @Autowired
    private GroupShipHandler groupShipHandler;

    @Autowired
    private IUserExtInfoService userExtInfoService;

    /**
     * 申请添加好友
     *
     * @param dto
     * @return
     */
    @PostMapping("/addUserFriend")
    public ResponseWrap<Void> addUserFriend(@RequestBody AddUserFriendDTO dto) {
        UserInfo userInfo = userInfoService.getById(dto.getFriendId());
        if (null == userInfo) return ResponseWrap.<Void>instance().notFound("用户信息不存在");
        friendApplyHandler.apply(dto);
        return ResponseWrap.<Void>instance().ok();
    }

    /**
     * 申请加入群聊
     *
     * @param dto
     * @return
     */
    @PostMapping("/addUserGroup")
    public ResponseWrap<Void> addUserGroup(@RequestBody AddUserGroupDTO dto) {
        GroupInfo groupInfo = groupInfoService.getInfoByCode(dto.getGroupCode());
        if (null == groupInfo) return ResponseWrap.<Void>instance().notFound("群聊信息不存在");
        groupApplyHandler.apply(dto, groupInfo);
        return ResponseWrap.<Void>instance().ok();
    }

    /**
     * 根据群code搜索群
     *
     * @param dto
     * @return
     */
    @PostMapping("/getUserGroupInfo")
    public ResponseWrap<GroupInfoVO> getUserGroupInfo(@RequestBody UserGroupDTO dto) {
        GroupInfo groupInfo = groupInfoService.getInfoByCode(dto.getGroupCode());
        if (null == groupInfo) return ResponseWrap.<GroupInfoVO>instance().notFound("群不存在");
        return ResponseWrap.<GroupInfoVO>instance().wrap(groupShipHandler.getUserGroupInfo(dto, groupInfo), "查询成功");
    }

    /**
     * 根据用户账号搜索用户
     *
     * @param dto
     * @return
     */
    @PostMapping("/getUserFriendInfo")
    public ResponseWrap<UserInfoFriendVO> getUserFriendInfo(@RequestBody UserFriendDTO dto) {
        UserInfo userInfo = userInfoService.getInfoByAccount(dto.getUserAccount());
        if (null == userInfo) return ResponseWrap.<UserInfoFriendVO>instance().notFound("账号不存在");
        UserExtInfo userExt = userExtInfoService.getById(userInfo.getId());
        if (null == userExt) return ResponseWrap.<UserInfoFriendVO>instance().notFound("用户扩展信息不存在");
        return ResponseWrap.<UserInfoFriendVO>instance().wrap(friendShipHandler.getUserFriendInfo(dto, userInfo, userExt), "查询成功");
    }


    /**
     * 获取我收到的申请列表
     *
     * @param userId
     * @return
     */
    @GetMapping("/getApplyList/{userId}")
    public ResponseWrap<List<ApplyRecord>> getApplyList(@PathVariable("userId") String userId) {
        return ResponseWrap.<List<ApplyRecord>>instance().wrap(applyRecordService.getApplyList(userId), "查询成功");
    }

    /**
     * 获取我的申请列表
     *
     * @param userId
     * @return
     */
    @GetMapping("/getSendApplyList/{userId}")
    public ResponseWrap<List<ApplyRecord>> getSendApplyList(@PathVariable("userId") String userId) {
        return ResponseWrap.<List<ApplyRecord>>instance().wrap(applyRecordService.getSendApplyList(userId), "查询成功");
    }

    /**
     * 处理申请
     *
     * @param dto
     * @return
     */
    @PostMapping("/handleApply")
    public ResponseWrap<Void> handleApply(@RequestBody HandleApplyRecordDTO dto) {
        ApplyRecord record = applyRecordService.getRecordById(dto.getApplyId());
        if (null == record) return ResponseWrap.<Void>instance().notFound("申请记录不存在!");
        if (record.getEventType().equals(EventTypeEnum.FRIEND_APPLY.name())) friendApplyHandler.handler(dto, record);
        if (record.getEventType().equals(EventTypeEnum.GROUP_APPLY.name())) groupApplyHandler.handler(dto, record);
        record.setStatus(dto.getStatus());
        applyRecordService.updateById(record);
        return ResponseWrap.<Void>instance().ok();
    }

}
