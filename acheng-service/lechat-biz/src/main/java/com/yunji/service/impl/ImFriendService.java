package com.yunji.service.impl;

import com.yunji.common.base.BaseService;
import com.yunji.common.exception.BindApiException;
import com.yunji.dto.AccidDto;
import com.yunji.dto.RelationAddDto;
import com.yunji.dto.RelationDeleteDto;
import com.yunji.dto.SearchFriendDto;
import com.yunji.enums.ImResultEnum;
import com.yunji.mapper.ImFriendApplyRecordMapper;
import com.yunji.mapper.ImFriendMapper;
import com.yunji.mapper.ImRegMapper;
import com.yunji.mapper.UserMemberMapper;
import com.yunji.model.ImFriend;
import com.yunji.model.ImFriendApplyRecord;
import com.yunji.model.UserMember;
import com.yunji.service.ImRelationService;
import com.yunji.utils.SnowflakeIdWorker;
import com.yunji.vo.ImCommonVo;
import com.yunji.vo.UserInfoVo;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@Slf4j
@AllArgsConstructor
public class ImFriendService extends BaseService {

    private ImFriendMapper imFriendMapper;
    @Autowired
    private ImRelationService imRelationService;

    @Autowired
    private ImFriendApplyRecordMapper imFriendApplyRecordMapper;

    private ImRegMapper imRegMapper;

    private UserMemberMapper userMemberMapper;

    public int deleteByPrimaryKey(Integer id) {
        return imFriendMapper.deleteByPrimaryKey(id);
    }

    public int insert(ImFriend record) {
        return imFriendMapper.insert(record);
    }

    public int insertSelective(ImFriend record) {
        return imFriendMapper.insertSelective(record);
    }

    public ImFriend selectByPrimaryKey(Integer id) {
        return imFriendMapper.selectByPrimaryKey(id);
    }

    public int updateByPrimaryKeySelective(ImFriend record) {
        return imFriendMapper.updateByPrimaryKeySelective(record);
    }

    public int updateByPrimaryKey(ImFriend record) {
        return imFriendMapper.updateByPrimaryKeySelective(record);
    }

    public ImFriend selectFriendRelation(Map map) {
        return imFriendMapper.selectFriendRelation(map);
    }

    public List<ImFriend> selectMyFriendApply(Map map) {
        return imFriendMapper.selectMyFriendApply(map);
    }

    public int countMyFriendApply(String faccid) {
        return imFriendApplyRecordMapper.countMyFriendApply(faccid);
    }

    public List<ImFriend> selectMyAllFriendList(String accid) {
        return imFriendMapper.selectMyAllFriendList(accid);
    }

    public List<ImFriend> selectFriendApplyAll(String faccid) {
        return imFriendMapper.selectFriendApplyAll(faccid);
    }

    public List<ImFriend> selectMyAllRelationList(String accid) {
        return imFriendMapper.selectMyAllRelationList(accid);
    }

    public ImCommonVo addFriend(RelationAddDto dto) {
        ImCommonVo vo = imRelationService.addFriend(dto);
        if (vo.getCode() == 200) {


            //这里要如果有申请过，状态需修改
            /*Map<String, Object> map = new HashMap<String, Object>();
            map.put("accid", dto.getAccid());
            map.put("faccid", dto.getFaccid());
            ImFriend friend = this.selectFriendRelation(map);
            if (friend == null) {

                friend = new ImFriend();
                SnowflakeIdWorker idWorker = new SnowflakeIdWorker(0, 0);
                BeanUtils.copyProperties(dto, friend);
                long uid = idWorker.nextId();
                friend.setUuid(Long.toString(uid));
                friend.setType(Integer.valueOf(dto.getType()));
                friend.setJoinTime(System.currentTimeMillis());
                int count = this.insertSelective(friend);
                if (count > 0) {
                    return vo;
                } else {
                    log.error("好友添加失败code={}", ImResultEnum.ADD_FRIEND_ERROR.getCode());
                    throw new BindApiException(ImResultEnum.ADD_FRIEND_ERROR.getCode(), ImResultEnum.ADD_FRIEND_ERROR.getMessage());
                }
            } else {
                friend.setType(Integer.valueOf(dto.getType()));
                int count = this.updateByPrimaryKeySelective(friend);
                if (count > 0) {
                    return vo;
                } else {
                    log.error("修改好友失败code={}", ImResultEnum.UPDATE_FRIEND_ERROR.getCode());
                    throw new BindApiException(ImResultEnum.UPDATE_FRIEND_ERROR.getCode(), ImResultEnum.UPDATE_FRIEND_ERROR.getMessage());
                }
            }*/


            //将好友申请记录同好友关系分开来,这里只操作好友申请记录表
            Map<String, Object> param = new HashMap<String, Object>();
            param.put("accid", dto.getAccid());
            param.put("faccid", dto.getFaccid());
            ImFriendApplyRecord record = imFriendApplyRecordMapper.getOneApplyRecord(param);
            if (record == null) {
                //插入申请记录
                record = new ImFriendApplyRecord();
                BeanUtils.copyProperties(dto, record);
                record.setUuid(Long.toString(new SnowflakeIdWorker(0, 0).nextId()));
                record.setType(Integer.valueOf(dto.getType()));
                record.setJoinTime(System.currentTimeMillis());
                int count = imFriendApplyRecordMapper.insertApplyRecord(record);
                if (count > 0) {
                    return vo;
                } else {
                    log.error("好友申请添加失败code={}", ImResultEnum.ADD_FRIEND_ERROR.getCode());
                    throw new BindApiException(ImResultEnum.ADD_FRIEND_ERROR.getCode(), ImResultEnum.ADD_FRIEND_ERROR.getMessage());
                }
            } else {
                //修改
                record.setType(Integer.valueOf(dto.getType()));
                int count = imFriendApplyRecordMapper.updateApplyRecordType(record);
                if (count > 0) {
                    return vo;
                } else {
                    log.error("修改好友申请失败code={}", ImResultEnum.UPDATE_FRIEND_ERROR.getCode());
                    throw new BindApiException(ImResultEnum.UPDATE_FRIEND_ERROR.getCode(), ImResultEnum.UPDATE_FRIEND_ERROR.getMessage());
                }
            }
        } else {
            throw new BindApiException(vo.getCode(), "云信添加友好失败");
        }
    }


    /**
     * 处理好友请求
     *
     * @param dto
     * @return
     */
    public int handleApply(RelationAddDto dto) {
        ImCommonVo vo = imRelationService.addFriend(dto);
        if (vo.getCode() == 200) {
            if (Integer.valueOf(dto.getType()).equals(3)) {
                //同意加好友
                //改变请求状态
                ImFriendApplyRecord imFriendApplyRecord = new ImFriendApplyRecord();
                imFriendApplyRecord.setAccid(dto.getFaccid());
                imFriendApplyRecord.setFaccid(dto.getAccid());
                imFriendApplyRecord.setType(3);
                int result = imFriendApplyRecordMapper.updateApplyRecordType(imFriendApplyRecord);
                if (result > 0) {
                    Map<String, Object> map = new HashMap<String, Object>();
                    map.put("accid", dto.getAccid());
                    map.put("faccid", dto.getFaccid());
                    ImFriend friend = this.selectFriendRelation(map);
                    if (friend == null) {
                        friend = new ImFriend();
                        SnowflakeIdWorker idWorker = new SnowflakeIdWorker(0, 0);
                        BeanUtils.copyProperties(dto, friend);
                        long uid = idWorker.nextId();
                        friend.setAccid(dto.getFaccid());
                        friend.setFaccid(dto.getAccid());
                        friend.setUuid(Long.toString(uid));
                        friend.setType(Integer.valueOf(dto.getType()));
                        friend.setJoinTime(System.currentTimeMillis());
                        int count = this.insertSelective(friend);
                        if (count > 0) {
                            return 1;
                        } else {
                            log.error("好友添加失败code={}", ImResultEnum.ADD_FRIEND_ERROR.getCode());
                            throw new BindApiException(ImResultEnum.ADD_FRIEND_ERROR.getCode(), ImResultEnum.ADD_FRIEND_ERROR.getMessage());
                        }
                    } else {
                        friend.setType(3);
                        int count = this.updateByPrimaryKeySelective(friend);
                        if (count > 0) {
                            return 1;
                        } else {
                            log.error("修改好友失败code={}", ImResultEnum.UPDATE_FRIEND_ERROR.getCode());
                            throw new BindApiException(ImResultEnum.UPDATE_FRIEND_ERROR.getCode(), ImResultEnum.UPDATE_FRIEND_ERROR.getMessage());
                        }
                    }
                }
            } else {
                //拒绝加好友
                ImFriendApplyRecord imFriendApplyRecord = new ImFriendApplyRecord();
                imFriendApplyRecord.setAccid(dto.getFaccid());
                imFriendApplyRecord.setFaccid(dto.getAccid());
                imFriendApplyRecord.setType(4);
                imFriendApplyRecordMapper.updateApplyRecordType(imFriendApplyRecord);
                return 1;
            }
        } else {
            throw new BindApiException(vo.getCode(), "云信添加友好失败");
        }
        return 0;
    }

    public List<UserInfoVo> myFriendList(AccidDto dto) {
        Map<String, Object> map = new HashMap<String, Object>();
        map.put("startNo", (dto.getPageNo() - 1) * dto.getPageSize());
        map.put("pageSize", dto.getPageSize() + 1);
        map.put("accid", dto.getAccid());
        List<ImFriend> friendList = imFriendMapper.selectMyFriendList(map);
        List<String> friendAccid = new ArrayList<String>();
        if (null != friendList && friendList.size() > 0) {

            for (ImFriend friend : friendList) {
                if (dto.getAccid().equals(friend.getAccid())) {
                    friendAccid.add(friend.getFaccid());
                } else {
                    friendAccid.add(friend.getAccid());
                }

            }
        }
        if (friendAccid.size() <= 0) {
            return null;
        }

        Map<String, Object> regMap = new HashMap<String, Object>();
        regMap.put("startNo", (dto.getPageNo() - 1) * dto.getPageSize());
        regMap.put("pageSize", dto.getPageSize() + 1);
        regMap.put("list", friendAccid);
//	 List<ImReg> regList= imRegManager.selectMyFriendByAccid(regMap);
        List<UserMember> memberList = userMemberMapper.selectMyFriendByMemberId(regMap);
        List<UserInfoVo> inforList = memberList.stream().map(e -> new UserInfoVo(e.getNickName(), e.getHeadImage(), e.getMemberUid(), e.getCountryName(), e.getCountryCode(), e.getUserMobile(), e.getJoinStatus())).collect(Collectors.toList());
        return inforList;

    }

    public List<UserInfoVo> searchMyFriendList(SearchFriendDto dto) {
//	  Map<String,Object> map=new HashMap<String,Object>();
//		 map.put("startNo",  (dto.getPageNo() - 1) * dto.getPageSize());
//		 map.put("pageSize", dto.getPageSize()+1);
//		 map.put("accid", dto.getAccid());
//	 List<ImFriend> friendList= imFriendManager.selectMyFriendList(map);
        List<ImFriend> friendList = imFriendMapper.selectMyAllFriendList(dto.getAccid());
        List<String> friendAccid = new ArrayList<String>();
        if (null != friendList && friendList.size() > 0) {

            for (ImFriend friend : friendList) {
                if (dto.getAccid().equals(friend.getAccid())) {
                    friendAccid.add(friend.getFaccid());
                } else {
                    friendAccid.add(friend.getAccid());
                }

            }
        }
        if (friendAccid.size() <= 0) {
            return null;
        }

        Map<String, Object> regMap = new HashMap<String, Object>();
        regMap.put("startNo", (dto.getPageNo() - 1) * dto.getPageSize());
        regMap.put("pageSize", dto.getPageSize() + 1);
        regMap.put("searchName", dto.getSearchName());
        regMap.put("list", friendAccid);
        List<UserMember> memberList = userMemberMapper.selectMyFriendByMemberId(regMap);
        List<UserInfoVo> inforList = memberList.stream().map(e -> new UserInfoVo(e.getNickName(), e.getHeadImage(), e.getMemberUid(), e.getCountryCode(), e.getCountryName(), e.getUserMobile(), e.getJoinStatus())).collect(Collectors.toList());
        return inforList;


    }

    public ImCommonVo deleteFriend(RelationDeleteDto dto) {

        ImCommonVo commonVo = imRelationService.removeFriend(dto);
        if (commonVo.getCode() == 200) {
            Map<String, Object> map = new HashMap<String, Object>();
            map.put("accid", dto.getAccid());
            map.put("faccid", dto.getFaccid());
            imFriendMapper.deleteFriendRelcation(map);
            //同时删除好友申请记录
            imFriendApplyRecordMapper.deleteApplyRecord(map);
            return commonVo;
        } else {
            throw new BindApiException(commonVo.getCode(), "云信删好友失败");
        }
    }

    /**
     * 老黄写的
     *
     * @param dto
     * @return
     */
    public Map<String, Object> myFriendApplyList(AccidDto dto) {
        Map<String, Object> map = new HashMap<String, Object>();
        map.put("startNo", (dto.getPageNo() - 1) * dto.getPageSize());
        map.put("pageSize", dto.getPageSize() + 1);
        map.put("faccid", dto.getAccid());
        List<ImFriend> friendList = imFriendMapper.selectMyFriendApply(map);
        return listToMap(friendList, dto.getPageSize());

    }

    /**
     * 好友申请列表 wrf
     *
     * @param dto
     * @return
     */
    public Map<String, Object> listFriendApply(AccidDto dto) {
        Map<String, Object> map = new HashMap<String, Object>();
        map.put("startNo", (dto.getPageNo() - 1) * dto.getPageSize());
        map.put("pageSize", dto.getPageSize() + 1);
        map.put("faccid", dto.getAccid());
        List<ImFriendApplyRecord> friendList = imFriendApplyRecordMapper.selectMyFriendApply(map);
        return listToMapNew(friendList, dto.getPageSize());

    }

    public Map<String, Object> listToMap(List<ImFriend> list, Integer pageSize) {

        Map<String, Object> map = new HashMap<String, Object>();
        Integer isEnd = 1;
        if (null != list && list.size() == (pageSize + 1)) {
            isEnd = 0;
            List<ImFriend> returnList = list.subList(0,
                    list.size() > pageSize ? pageSize : list.size());
            map.put("isEnd", isEnd);
            map.put("list", returnList);
        } else {
            if (list == null) {
                list = new ArrayList<ImFriend>();
            }
            map.put("isEnd", isEnd);
            map.put("list", list);
        }

        return map;
    }

    public Map<String, Object> listToMapNew(List<ImFriendApplyRecord> list, Integer pageSize) {

        Map<String, Object> map = new HashMap<String, Object>();
        Integer isEnd = 1;
        if (null != list && list.size() == (pageSize + 1)) {
            isEnd = 0;
            List<ImFriendApplyRecord> returnList = list.subList(0,
                    list.size() > pageSize ? pageSize : list.size());
            map.put("isEnd", isEnd);
            map.put("list", returnList);
        } else {
            if (list == null) {
                list = new ArrayList<ImFriendApplyRecord>();
            }
            map.put("isEnd", isEnd);
            map.put("list", list);
        }

        return map;
    }


}