package cn.acheng1314.im.handler.apply;

import acheng1314.cn.util.SnowFlake;
import cn.acheng1314.im.dto.AddUserFriendDTO;
import cn.acheng1314.im.dto.HandleApplyRecordDTO;
import cn.acheng1314.im.entity.ApplyRecord;
import cn.acheng1314.im.entity.UserFriendShip;
import cn.acheng1314.im.enums.ApplyStatusEnum;
import cn.acheng1314.im.enums.EventTypeEnum;
import cn.acheng1314.im.handler.event.OfflineEventHandler;
import cn.acheng1314.im.service.IApplyRecordService;
import cn.acheng1314.im.service.IUserFriendShipService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * 好友申请处理器
 */
@Service
public class FriendApplyHandler {

    @Autowired
    private IApplyRecordService applyRecordService;

    @Autowired
    private OfflineEventHandler offlineEventHandler;

    @Autowired
    private IUserFriendShipService userFriendShipService;

    /**
     * 好友申请
     *
     * @param dto
     */
    public void apply(AddUserFriendDTO dto) {
        //封装申请记录
        ApplyRecord applyRecord = new ApplyRecord();
        applyRecord.setId(SnowFlake.nextId() + "");
        applyRecord.setSender(dto.getUserId());
        applyRecord.setReceiver(dto.getFriendId());
        applyRecord.setEventType(EventTypeEnum.FRIEND_APPLY.name());
        applyRecord.setStatus(ApplyStatusEnum.UNPROCESSED.getStatus());
        applyRecordService.save(applyRecord);
        offlineEventHandler.messageOnEvent(dto.getFriendId(), dto.getUserId(), EventTypeEnum.FRIEND_APPLY);
    }

    /**
     * 好友申请处理
     *
     * @param dto
     * @param record
     */
    public void handler(HandleApplyRecordDTO dto, ApplyRecord record) {
        if (!dto.getStatus().equals(ApplyStatusEnum.REFUSE.getStatus())) return;
        String code = SnowFlake.nextId() + "";
        List<UserFriendShip> list = new ArrayList<>();
        list.add(UserFriendShip.builder().id(SnowFlake.nextId() + "")
                .userId(record.getSender())
                .friendId(record.getReceiver())
                .userPairingCode(code)
                .build());
        list.add(UserFriendShip.builder().id(SnowFlake.nextId() + "")
                .userId(record.getReceiver())
                .friendId(record.getSender())
                .userPairingCode(code)
                .build());
        userFriendShipService.saveBatch(list);
    }

}
