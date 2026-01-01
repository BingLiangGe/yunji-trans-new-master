package com.yunji.service;

import com.yunji.dto.AdvanceGroupAddDto;
import com.yunji.dto.AdvanceGroupAddMgrDto;
import com.yunji.dto.AdvanceGroupCreateDto;
import com.yunji.dto.AdvanceGroupDetailDto;
import com.yunji.dto.AdvanceGroupGetJoinGroupDto;
import com.yunji.dto.AdvanceGroupGetMuteListDto;
import com.yunji.dto.AdvanceGroupHandOverDto;
import com.yunji.dto.AdvanceGroupKickDto;
import com.yunji.dto.AdvanceGroupMarkReadInfoDto;
import com.yunji.dto.AdvanceGroupMsgRemindDto;
import com.yunji.dto.AdvanceGroupMuteAllDto;
import com.yunji.dto.AdvanceGroupMuteListDto;
import com.yunji.dto.AdvanceGroupNickUpdateDto;
import com.yunji.dto.AdvanceGroupQueryDto;
import com.yunji.dto.AdvanceGroupRemoveDto;
import com.yunji.dto.AdvanceGroupRemoveMgrDto;
import com.yunji.dto.AdvanceGroupLeaveDto;
import com.yunji.dto.AdvanceGroupUpdateDto;
import com.yunji.vo.ImCommonVo;
import com.yunji.vo.ImGetJoinInfoVo;
import com.yunji.vo.ImGroupCreateVo;
import com.yunji.vo.ImGroupDetailVo;
import com.yunji.vo.ImGroupJoinVo;
import com.yunji.vo.ImGroupMuteListVo;
import com.yunji.vo.ImGroupQueryVo;

/**
 * 群服务
 */
public interface IMAdvGroupService {

    /**
     * =======高级群========
     **/

    /**
     * 创建群
     *
     * @param dto
     * @return
     */
    ImGroupCreateVo createAdvGroup(AdvanceGroupCreateDto dto);

    /**
     * 拉人入群
     *
     * @param dto
     * @return
     */
    ImGroupJoinVo joinAdvGroup(AdvanceGroupAddDto dto);

    /**
     * 解散群
     *
     * @param dto
     * @return
     */
    ImCommonVo removeAdvGroup(AdvanceGroupRemoveDto dto);

    /**
     * 踢人出群
     *
     * @param dto
     * @return
     */
    ImCommonVo kickAdvGroup(AdvanceGroupKickDto dto);

    /**
     * 编辑群资料
     *
     * @param dto
     * @return
     */
    ImCommonVo updateAdvGroup(AdvanceGroupUpdateDto dto);

    /**
     * 群信息与成员列表查询
     *
     * @param dto
     * @return
     */
    ImGroupQueryVo queryAdvGroup(AdvanceGroupQueryDto dto);

    /**
     * 获取群组详细信息
     *
     * @param dto
     * @return
     */
    ImGroupDetailVo getGroupDetail(AdvanceGroupDetailDto dto);

    //<T>T getMarkReadMsgInfo(ImUserAdvanceGroupMarkReadInfoDto dto);//获取群组已读消息的已读详情信息

    /**
     * 移交群主
     *
     * @param dto
     * @return
     */
    ImCommonVo handOverGroupOwner(AdvanceGroupHandOverDto dto);

    /**
     * 任命管理员
     *
     * @param dto
     * @return
     */
    ImCommonVo addAdvGroupMgr(AdvanceGroupAddMgrDto dto);

    /**
     * 移除管理员
     *
     * @param dto
     * @return
     */
    ImCommonVo removeAdvGroupMgr(AdvanceGroupRemoveMgrDto dto);

    /**
     * 获取某用户所加入的群信息
     *
     * @param dto
     * @return
     */
    ImGetJoinInfoVo getJoinGroup(AdvanceGroupGetJoinGroupDto dto);

    /**
     * 修改群昵称我在群中的昵称
     *
     * @param dto
     * @return
     */
    ImCommonVo nickModify(AdvanceGroupNickUpdateDto dto);

    /**
     * 修改消息提醒开关
     *
     * @param dto
     * @return
     */
    ImCommonVo msgRemind(AdvanceGroupMsgRemindDto dto);

    /**
     * 禁言群成员
     *
     * @param dto
     * @return
     */
    ImCommonVo muteList(AdvanceGroupMuteListDto dto);

    /**
     * 主动退群
     *
     * @param dto
     * @return
     */
    ImCommonVo leaveGroup(AdvanceGroupLeaveDto dto);

    /**
     * 将群组整体禁言
     *
     * @param dto
     * @return
     */
    ImCommonVo muteAll(AdvanceGroupMuteAllDto dto);

    /**
     * 获取群组禁言列表
     *
     * @param dto
     * @return
     */
    ImGroupMuteListVo getGroupMuteList(AdvanceGroupGetMuteListDto dto);

}
