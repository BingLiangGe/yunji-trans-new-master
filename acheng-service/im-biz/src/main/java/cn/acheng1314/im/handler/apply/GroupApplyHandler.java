package cn.acheng1314.im.handler.apply;

import acheng1314.cn.util.SnowFlake;
import cn.acheng1314.im.dto.AddUserGroupDTO;
import cn.acheng1314.im.dto.HandleApplyRecordDTO;
import cn.acheng1314.im.entity.ApplyRecord;
import cn.acheng1314.im.entity.GroupInfo;
import cn.acheng1314.im.entity.UserGroupShip;
import cn.acheng1314.im.enums.ApplyStatusEnum;
import cn.acheng1314.im.enums.EventTypeEnum;
import cn.acheng1314.im.handler.event.OfflineEventHandler;
import cn.acheng1314.im.service.IApplyRecordService;
import cn.acheng1314.im.service.IUserGroupShipService;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * 群聊申请处理器
 */
@Service
public class GroupApplyHandler {

    @Autowired
    private IUserGroupShipService userGroupShipService;

    @Autowired
    private IApplyRecordService applyRecordService;

    @Autowired
    private OfflineEventHandler offlineEventHandler;

    /**
     * 加入群聊申请
     *
     * @param dto
     */
    public void apply(AddUserGroupDTO dto, GroupInfo groupInfo) {
        UserGroupShip userGroupShip = userGroupShipService.getOne(Wrappers.<UserGroupShip>lambdaQuery()
                .eq(UserGroupShip::getGroupId, groupInfo.getId())
                .eq(UserGroupShip::getPower, Boolean.TRUE));
        //封装申请记录
        ApplyRecord applyRecord = new ApplyRecord();
        applyRecord.setId("");
        applyRecord.setSender(dto.getUserId());
        applyRecord.setReceiver(userGroupShip.getUserId());
        applyRecord.setEventType(EventTypeEnum.GROUP_APPLY.name());
        applyRecord.setStatus(ApplyStatusEnum.UNPROCESSED.getStatus());
        applyRecordService.save(applyRecord);
        offlineEventHandler.messageOnEvent(userGroupShip.getUserId(), dto.getUserId(), EventTypeEnum.GROUP_APPLY);
    }

    /**
     * 群聊申请处理
     *
     * @param dto
     * @param record
     */
    public void handler(HandleApplyRecordDTO dto, ApplyRecord record) {
        if (!dto.getStatus().equals(ApplyStatusEnum.REFUSE.getStatus())) return;
        userGroupShipService.save(UserGroupShip.builder()
                .id(SnowFlake.nextId() + "")
                .groupId(record.getGroupId())
                .userId(record.getSender())
                .joinTime(LocalDateTime.now())
                .build());
    }

}
