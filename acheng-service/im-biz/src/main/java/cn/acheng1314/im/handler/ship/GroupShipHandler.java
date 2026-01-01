package cn.acheng1314.im.handler.ship;

import acheng1314.cn.exceptions.ValidFailedException;
import acheng1314.cn.util.SnowFlake;
import cn.acheng1314.im.dto.AddGroupDTO;
import cn.acheng1314.im.dto.TransferableGroupDTO;
import cn.acheng1314.im.dto.UserGroupDTO;
import cn.acheng1314.im.entity.GroupInfo;
import cn.acheng1314.im.entity.UserGroupShip;
import cn.acheng1314.im.enums.EventTypeEnum;
import cn.acheng1314.im.handler.event.OfflineEventHandler;
import cn.acheng1314.im.service.IGroupInfoService;
import cn.acheng1314.im.service.IUserGroupShipService;
import cn.acheng1314.im.vo.GroupInfoVO;
import cn.acheng1314.im.vo.GroupListVO;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 群聊消息相关处理器
 */
@Service
public class GroupShipHandler {

    @Autowired
    private IUserGroupShipService userGroupShipService;

    @Autowired
    private IGroupInfoService groupInfoService;

    @Autowired
    private OfflineEventHandler offlineEventHandler;

    /**
     * 根据群聊编码查询群聊信息
     *
     * @param dto
     * @return
     */
    public GroupInfoVO getUserGroupInfo(UserGroupDTO dto, GroupInfo groupInfo) {
        return GroupInfoVO.builder().groupId(groupInfo.getId())
                .groupCode(groupInfo.getGroupCode())
                .groupName(groupInfo.getGroupName())
                .createTime(groupInfo.getCreateTime())
                .headPicUrl(groupInfo.getHeadPicUrl())
                .signature(groupInfo.getSignature())
                .isGroup(userGroupShipService.checkGroup(dto.getUserId(), groupInfo.getId()))
                .build();
    }

    /**
     * 创建群聊
     *
     * @param dto
     */
    public void addGroup(AddGroupDTO dto) {
        //创建群信息
        GroupInfo groupInfo = new GroupInfo();
        String groupId = SnowFlake.nextId() + "";
        groupInfo.setId(groupId);
        groupInfo.setGroupName(dto.getGroupName());
        groupInfo.setGroupCode(SnowFlake.nextId() + "");
        groupInfo.setHeadPicUrl(dto.getHeadPicUrl());
        groupInfo.setSignature(dto.getSignature());
        groupInfoService.save(groupInfo);
        //保存群员关联表
        List<UserGroupShip> collect = dto.getUserIds().stream().map(userId -> {
            UserGroupShip userGroupShip = new UserGroupShip();
            userGroupShip.setId(SnowFlake.nextId() + "");
            userGroupShip.setGroupId(groupInfo.getId());
            userGroupShip.setUserId(userId);
            userGroupShip.setJoinTime(LocalDateTime.now());
            return userGroupShip;
        }).collect(Collectors.toList());
        //添加群主
        UserGroupShip userGroupShip = new UserGroupShip();
        userGroupShip.setId(SnowFlake.nextId() + "");
        userGroupShip.setGroupId(groupInfo.getId());
        userGroupShip.setUserId(dto.getUserId());
        userGroupShip.setPower(Boolean.TRUE);
        userGroupShip.setJoinTime(LocalDateTime.now());
        collect.add(userGroupShip);
        userGroupShipService.saveBatch(collect);
        //异步处理所有被邀请人员
        offlineEventHandler.groupMessage(collect.stream().map(UserGroupShip::getUserId).collect(Collectors.toList()), dto.getUserId(), groupInfo, EventTypeEnum.INVITE_GROUP_APPLY);
    }

    /**
     * 查询群聊列表
     *
     * @param userId
     * @return
     */
    public List<GroupListVO> groupList(String userId) {
        //群列表
        List<UserGroupShip> userGroup = userGroupShipService.list(Wrappers.<UserGroupShip>lambdaQuery().eq(UserGroupShip::getUserId, userId));
        if (CollectionUtils.isEmpty(userGroup))
            return new ArrayList<>();
        List<String> groupList = userGroup.stream()
                .map(UserGroupShip::getGroupId)
                .collect(Collectors.toList());
        //群人数
        List<GroupListVO> groupListVOS = userGroupShipService.countGroups(groupList);
        Map<String, GroupListVO> number = groupListVOS.stream().collect(Collectors.toMap(GroupListVO::getGroupId, groupInfo -> groupInfo));
        //群信息
        List<GroupInfo> groupInfos = groupInfoService.list(Wrappers.<GroupInfo>lambdaQuery().in(GroupInfo::getId, groupList));
        Map<String, GroupInfo> map = groupInfos.stream().collect(Collectors.toMap(GroupInfo::getId, groupInfo -> groupInfo));
        //封装返回数据
        return userGroup.stream().map(userGroupShip -> {
            UserGroupShip userFriendShip = JSONObject.parseObject(JSONObject.toJSONString(userGroupShip), UserGroupShip.class);
            GroupListVO groupListVO = new GroupListVO();
            groupListVO.setGroupId(userFriendShip.getGroupId());
            groupListVO.setStatus(userFriendShip.getStatus());
            groupListVO.setPower(userFriendShip.getPower());
            GroupListVO numberVO = number.get(userFriendShip.getGroupId());
            if (null != numberVO)
                groupListVO.setNumber(numberVO.getNumber());
            GroupInfo groupInfo = map.get(userFriendShip.getGroupId());
            if (null == groupInfo)
                return groupListVO;
            groupListVO.setGroupName(groupInfo.getGroupName());
            groupListVO.setHeadPicUrl(groupInfo.getHeadPicUrl());
            return groupListVO;
        }).collect(Collectors.toList());
    }

    /**
     * 退出群聊
     *
     * @param userId  用户id
     * @param groupId 群聊id
     */
    public void outGroup(String userId, String groupId) {
        GroupInfo one = groupInfoService.getOne(Wrappers.<GroupInfo>lambdaQuery().eq(GroupInfo::getId, groupId));
        if (null == one) {
            throw new ValidFailedException("群聊不存在");
        }
        UserGroupShip groupShip = userGroupShipService.getOne(Wrappers.<UserGroupShip>lambdaQuery()
                .eq(UserGroupShip::getGroupId, groupId)
                .eq(UserGroupShip::getUserId, userId));
        if (groupShip.getPower()) {
            throw new ValidFailedException("群主无法退出群聊");
        }
        userGroupShipService.remove(Wrappers.<UserGroupShip>lambdaQuery()
                .eq(UserGroupShip::getUserId, userId)
                .eq(UserGroupShip::getGroupId, one.getId()));

        UserGroupShip power = userGroupShipService.getOne(Wrappers.<UserGroupShip>lambdaQuery()
                .eq(UserGroupShip::getGroupId, groupId)
                .eq(UserGroupShip::getPower, Boolean.TRUE));
        //退出群聊发送消息通知群主
        offlineEventHandler.messageOnEvent(power.getUserId(), userId, EventTypeEnum.OUT_GROUP_MESSAGE);
    }

    /**
     * 解散群聊
     *
     * @param userId  用户id
     * @param groupId 群聊id
     */
    public void dismissGroup(String userId, String groupId) {
        UserGroupShip groupShip = userGroupShipService.getOne(Wrappers.<UserGroupShip>lambdaQuery()
                .eq(UserGroupShip::getGroupId, groupId)
                .eq(UserGroupShip::getUserId, userId));
        if (!groupShip.getPower())
            throw new ValidFailedException("除群主外其他人无法解散群聊");
        GroupInfo one = groupInfoService.getOne(Wrappers.<GroupInfo>lambdaQuery().eq(GroupInfo::getId, groupId));
        List<UserGroupShip> list = userGroupShipService.list(Wrappers.<UserGroupShip>lambdaQuery().eq(UserGroupShip::getGroupId, groupId));
        //删除群与用户群关联表
        userGroupShipService.remove(Wrappers.<UserGroupShip>lambdaQuery().eq(UserGroupShip::getGroupId, groupId));
        groupInfoService.remove(Wrappers.<GroupInfo>lambdaQuery().eq(GroupInfo::getId, groupId));
        offlineEventHandler.groupMessage(list.stream().map(UserGroupShip::getUserId).collect(Collectors.toList()), userId, one, EventTypeEnum.GROUP_DISSOLUTION);
    }

    /**
     * 转让群
     * @param dto
     */
    public void transferableGroup(TransferableGroupDTO dto) {

    }
}
