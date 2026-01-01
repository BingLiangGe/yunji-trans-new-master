package com.yunji.service.impl;

//import com.alibaba.fastjson.JSONArray;

import com.alibaba.fastjson.JSONArray;
import com.yunji.common.base.BaseService;
import com.yunji.common.exception.BindApiException;
import com.yunji.dto.*;
import com.yunji.enums.ImResultEnum;
import com.yunji.mapper.ImGroupMapper;
import com.yunji.model.ImGroup;
import com.yunji.model.ImGroupDetail;
import com.yunji.model.ImReg;
import com.yunji.service.IMAdvGroupService;
import com.yunji.utils.SnowflakeIdWorker;
import com.yunji.vo.ImCommonVo;
import com.yunji.vo.ImGroupCreateVo;
import com.yunji.vo.ImGroupJoinVo;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Component
@Slf4j
@AllArgsConstructor
public class ImGroupService extends BaseService {

    private ImGroupMapper imGroupMapper;
    @Autowired
    private IMAdvGroupService iMAdvGroupService;
    //	@Autowired
//	private ImGroupDetailManager imGroupDetailManager;
    @Autowired
    private ImRegService imRegService;
    @Autowired
    private ImGroupDetailService imGroupDetailService;

    //	@Autowired
//	private UserMemberManager userMemberManager;
    public int deleteByPrimaryKey(Integer id) {
        return imGroupMapper.deleteByPrimaryKey(id);
    }

    public int insert(ImGroup record) {
        return imGroupMapper.insert(record);
    }

    public int insertSelective(ImGroup record) {
        return imGroupMapper.insertSelective(record);
    }

    public ImGroup selectByPrimaryKey(Integer id) {
        return imGroupMapper.selectByPrimaryKey(id);
    }

    public int updateByPrimaryKeySelective(ImGroup record) {
        return imGroupMapper.updateByPrimaryKeySelective(record);
    }

    public int updateByPrimaryKey(ImGroup record) {
        return imGroupMapper.updateByPrimaryKey(record);
    }

    public List<ImGroup> selectMyJoinGroup(Map<String, Object> map) {
        return imGroupMapper.selectMyJoinGroup(map);
    }

    public ImGroup selectByTid(String tid) {
        return imGroupMapper.selectByTid(tid);
    }

    public ImGroup selectByGoupUuid(String groupUuid) {
        return imGroupMapper.selectByGoupUuid(groupUuid);
    }

    public int deleteByGroupId(String groupUuid) {
        return imGroupMapper.deleteByGroupId(groupUuid);
    }

    public int updateByTidSelective(ImGroup record) {
        return imGroupMapper.updateByTidSelective(record);
    }

    public int deleteByTid(String tid) {
        return imGroupMapper.deleteByTid(tid);
    }

    /**
     * 创建群
     *
     * @param dto
     * @return
     */
    @Transactional
    public ImGroupCreateVo addGroup(AdvanceGroupCreateDto dto) {
        ImGroupCreateVo createVo = iMAdvGroupService.createAdvGroup(dto);
        if (null != createVo && createVo.getCode() == 200) {
            ImGroup group = new ImGroup();
            BeanUtils.copyProperties(dto, group);
            group.setGroupCreateBy(dto.getMemberUid());
            group.setTid(createVo.getTid());
            SnowflakeIdWorker idWorker = new SnowflakeIdWorker(0, 0);
            String groupUid = Long.toString(idWorker.nextId());
            group.setGroupUuid(groupUid);
            String members = dto.getMembers();
            //JSONArray memberList= JSONArray.parseArray(members);
            //群成员
            List<String> list = JSONArray.parseArray(members, String.class);
            if (list != null && !list.isEmpty()) {
                list.add(dto.getOwner());
            }
            List<ImGroupDetail> groupDetail = new ArrayList<ImGroupDetail>();
            Map<String, String> detailMap = new LinkedHashMap<>();
            int ownerCount = 0;
            for (String member : list) {
                if (member.equals(dto.getOwner()) && ownerCount >= 1) {
                    continue;
                }
                ImGroupDetail detail = new ImGroupDetail();
                detail.setTid(createVo.getTid());
                detail.setGroupUid(groupUid);
                detail.setAccid(member);
                ImReg reg = imRegService.selectByMemberUuid(member);
                detail.setNick(reg.getName());
                if (member.equals(dto.getOwner())) {
                    ownerCount++;
                }
                if (!detailMap.containsKey(detail.getTid() + detail.getAccid())) {
                    groupDetail.add(detail);
                    detailMap.put(detail.getTid() + detail.getAccid(), detail.getTid() + detail.getAccid());
                }

            }
            int memberCount = groupDetail.size();
            group.setMemberCount(memberCount);
            int count = this.insertSelective(group);
            if (count > 0) {

                //创建用户组明细
                imGroupDetailService.insertByBatch(groupDetail);

                return createVo;
            } else {
                log.error("code={},message={}", ImResultEnum.ADD_GROUP_ERROR.getCode(), ImResultEnum.ADD_GROUP_ERROR.getMessage());
                throw new BindApiException(ImResultEnum.ADD_GROUP_ERROR.getCode(), ImResultEnum.ADD_GROUP_ERROR.getMessage());
            }

        } else {
            log.error("云信创建群失败code={}", createVo.getCode());
            throw new BindApiException(createVo.getCode(), "云信创建群失败");
        }

    }

    /**
     * 拉人入群
     *
     * @param dto
     * @return
     */
    @Transactional
    public ImGroupJoinVo joinGroup(AdvanceGroupAddDto dto) {
        ImGroupJoinVo joinVo = iMAdvGroupService.joinAdvGroup(dto);
        if (joinVo != null && joinVo.getCode() == 200) {
            String members = dto.getMembers();
            //JSONArray memberList=JSONArray.parseArray(members);
            //群成员
            List<String> list = JSONArray.parseArray(members, String.class);
            int joinCount = list.size();
            List<ImGroupDetail> groupDetail = new ArrayList<ImGroupDetail>();
            for (String member : list) {
                ImGroupDetail detail = new ImGroupDetail();
                detail.setTid(dto.getTid());
                detail.setGroupUid(dto.getGroupUid());
                detail.setAccid(member);
                ImGroupDetail accidDetail = imGroupDetailService.selectOneByTidAndAccid(dto.getTid(), member);
                if (accidDetail == null) {
                    groupDetail.add(detail);
                }
            }
            if (groupDetail.size() == 0) {
                return joinVo;
            }

            int count = imGroupDetailService.insertByBatch(groupDetail);
            if (count > 0) {
                ImGroup group = this.selectByTid(dto.getTid());
                int memberCount = group.getMemberCount() + groupDetail.size();
                group.setMemberCount(memberCount);
                this.updateByPrimaryKeySelective(group);
                return joinVo;
            } else {
                log.error("拉人入群失败code={},message={}", ImResultEnum.JOIN_GROUP_ERROR.getCode(), ImResultEnum.JOIN_GROUP_ERROR.getMessage());
                throw new BindApiException(ImResultEnum.JOIN_GROUP_ERROR.getCode(), ImResultEnum.JOIN_GROUP_ERROR.getMessage());
            }
        } else {
            log.error("云信拉人入群失败code={}", joinVo.getCode());
            throw new BindApiException(joinVo.getCode(), "云信拉人入群失败");
        }

    }

    /**
     * 我加入的群
     *
     * @param dto
     * @return
     */
    public List<ImGroup> myJoinGroup(AccidDto dto) {
        Map<String, Object> map = new HashMap<String, Object>();
        map.put("startNo", (dto.getPageNo() - 1) * dto.getPageSize());
        map.put("pageSize", dto.getPageSize() + 1);
        map.put("accid", dto.getAccid());
        List<ImGroup> groupList = this.selectMyJoinGroup(map);

        return groupList;
    }

    /**
     * 解散群
     *
     * @param dto
     * @return
     */
    @Transactional
    public ImCommonVo removeGroup(AdvanceGroupRemoveDto dto) {
        ImGroup group = this.selectByTid(dto.getTid());
        if (dto.getOwner().equals(group.getOwner())) {
            ImCommonVo common = iMAdvGroupService.removeAdvGroup(dto);

            if (null != common && common.getCode() == 200) {

                int count = this.deleteByTid(dto.getTid());
                if (count > 0) {

                    imGroupDetailService.deleteByTid(dto.getTid());

                    return common;
                } else {
                    log.error("删除群出错code={}", ImResultEnum.DEL_GROUP_ERROR.getCode());
                    throw new BindApiException(ImResultEnum.DEL_GROUP_ERROR.getCode(), ImResultEnum.DEL_GROUP_ERROR.getMessage());
                }

            } else {
                log.error("云信解散群失败code={}", common.getCode());
                throw new BindApiException(common.getCode(), "云信解散群失败");
            }
        } else {
            log.error("没有权限删除解散群code={}", ImResultEnum.DEL_GROUP_NOT_PRIVILEGE.getCode());
            throw new BindApiException(ImResultEnum.DEL_GROUP_NOT_PRIVILEGE.getCode(), ImResultEnum.DEL_GROUP_NOT_PRIVILEGE.getMessage());
        }

    }

    /**
     * 踢人出群
     *
     * @param dto
     * @return
     */
    public ImCommonVo kickGroup(AdvanceGroupKickDto dto) {

        ImCommonVo commonVo = iMAdvGroupService.kickAdvGroup(dto);

        if (null != commonVo && commonVo.getCode() == 200) {
            String members = dto.getMembers();
            //JSONArray memberList=JSONArray.parseArray(members);
            List<String> list = JSONArray.parseArray(members, String.class);
            int kickCount = list.size();
            List<ImGroupDetail> groupDetail = new ArrayList<ImGroupDetail>();
            for (String member : list) {
                ImGroupDetail detail = new ImGroupDetail();
                detail.setTid(dto.getTid());
                detail.setAccid(member);
                groupDetail.add(detail);
            }

            int count = imGroupDetailService.batchDeleteByTidAndAccid(groupDetail);

            if (count > 0) {
                ImGroup group = this.selectByTid(dto.getTid());
                int memberCount = group.getMemberCount() - kickCount;
                if (memberCount > 0) {
                    group.setMemberCount(memberCount);
                    this.updateByPrimaryKeySelective(group);
                }
                return commonVo;
            } else {
                log.error("踢人出群失败code={}", ImResultEnum.KICK_GROUP_ERROR.getCode());
                throw new BindApiException(ImResultEnum.KICK_GROUP_ERROR.getCode(), ImResultEnum.KICK_GROUP_ERROR.getMessage());
            }

        } else {
            log.error("云信踢人出群失败code={}", commonVo.getCode());
            throw new BindApiException(commonVo.getCode(), "云信踢人出群失败");
        }
    }

    /**
     * 更新群
     *
     * @param dto
     * @return
     */
    public ImCommonVo updateGroup(AdvanceGroupUpdateDto dto) {

        ImCommonVo commonVo = iMAdvGroupService.updateAdvGroup(dto);
        if (null != commonVo && commonVo.getCode() == 200) {
            ImGroup group = new ImGroup();
            BeanUtils.copyProperties(dto, group);

            ImGroup tgroup = this.selectByTid(dto.getTid());
            group.setId(tgroup.getId());
            group.setGroupUuid(tgroup.getGroupUuid());

            int count = this.updateByPrimaryKeySelective(group);
            if (count > 0) {
                return commonVo;
            } else {
                log.error("群修改失败code={}", ImResultEnum.UPDATE_GROUP_ERROR.getCode());
                throw new BindApiException(ImResultEnum.UPDATE_GROUP_ERROR.getCode(), ImResultEnum.UPDATE_GROUP_ERROR.getMessage());
            }

        } else {
            log.error("云信修改群资料失败code={}", commonVo.getCode());
            throw new BindApiException(commonVo.getCode(), "云信修改群资料失败");
        }

    }

    /**
     * 移交群主
     *
     * @param dto
     * @return
     */
    @Transactional
    public ImCommonVo handOverOwner(AdvanceGroupHandOverDto dto) {

        ImCommonVo commonVo = iMAdvGroupService.handOverGroupOwner(dto);
        if (null != commonVo && commonVo.getCode() == 200) {


            if (dto.getLeave().equals("1")) {
                List<ImGroupDetail> groupDetail = new ArrayList<ImGroupDetail>();

                ImGroupDetail detail = new ImGroupDetail();
                detail.setTid(dto.getTid());
                detail.setAccid(dto.getOwner());
                groupDetail.add(detail);
                int icount = imGroupDetailService.batchDeleteByTidAndAccid(groupDetail);
                if (icount > 0) {
                    ImGroup group = this.selectByTid(dto.getTid());
                    ImGroup newGroup = new ImGroup();
                    newGroup.setId(group.getId());
                    newGroup.setMemberCount(group.getMemberCount() - 1);
                    this.updateByPrimaryKeySelective(newGroup);
                }
            } else {
                ImGroup group = this.selectByTid(dto.getTid());
                ImGroup newGroup = new ImGroup();
                newGroup.setId(group.getId());
                newGroup.setOwner(dto.getNewowner());
                this.updateByPrimaryKeySelective(newGroup);
            }


            return commonVo;

        } else {
            log.error("云信移交群主失败code={}", commonVo.getCode());
            throw new BindApiException(commonVo.getCode(), "云信移交群主失败");
        }


    }

    public ImCommonVo leaveGroup(AdvanceGroupLeaveDto dto) {
        ImCommonVo commonVo = iMAdvGroupService.leaveGroup(dto);
        if (null != commonVo && commonVo.getCode() == 200) {

            List<ImGroupDetail> groupDetail = new ArrayList<ImGroupDetail>();

            ImGroupDetail detail = new ImGroupDetail();
            detail.setTid(dto.getTid());
            detail.setAccid(dto.getAccid());
            groupDetail.add(detail);
            int count = imGroupDetailService.batchDeleteByTidAndAccid(groupDetail);
            if (count > 0) {
                ImGroup group = this.selectByTid(dto.getTid());
                ImGroup newGroup = new ImGroup();
                newGroup.setId(group.getId());
                newGroup.setMemberCount(group.getMemberCount() - 1);
                this.updateByPrimaryKeySelective(newGroup);
                return commonVo;
            } else {
                log.error("退群失败code={}", ImResultEnum.LEAVE_GROUP_ERROR.getCode());
                throw new BindApiException(ImResultEnum.LEAVE_GROUP_ERROR.getCode(), ImResultEnum.LEAVE_GROUP_ERROR.getMessage());
            }
        } else {
            log.error("云信退群失败code={}", commonVo.getCode());
            throw new BindApiException(commonVo.getCode(), "云信退群失败");
        }

    }

    public ImCommonVo nickModify(AdvanceGroupNickUpdateDto dto) {

        ImCommonVo commonVo = iMAdvGroupService.nickModify(dto);
        if (null != commonVo && commonVo.getCode() == 200) {

            ImGroupDetail groupDetail = imGroupDetailService.selectOneByTidAndAccid(dto.getTid(), dto.getAccid());
            groupDetail.setNick(dto.getNick());
            int count = imGroupDetailService.updateByPrimaryKeySelective(groupDetail);
            if (count > 0) {
                return commonVo;
            } else {
                log.error("修改昵称失败code={}", ImResultEnum.MODIFY_NICK_ERROR.getCode());
                throw new BindApiException(ImResultEnum.MODIFY_NICK_ERROR.getCode(), ImResultEnum.MODIFY_NICK_ERROR.getMessage());
            }

        } else {
            log.error("云信我的昵称修改失败code={}", commonVo.getCode());
            throw new BindApiException(commonVo.getCode(), "云信我的昵称修改失败");
        }

    }


}