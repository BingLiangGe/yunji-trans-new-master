package com.yunji.controller;
import acheng1314.cn.exceptions.NotFoundException;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.netflix.discovery.converters.Auto;
import com.yunji.common.exception.BindApiException;
import com.yunji.common.vo.ResultVO;
import com.yunji.dto.*;
import com.yunji.enums.ImResultEnum;
import com.yunji.mapper.UserMemberMapper;
import com.yunji.model.ImFriend;
import com.yunji.model.ImGroup;
import com.yunji.model.ImGroupDetail;
import com.yunji.model.UserMember;
import com.yunji.service.UserService;
import com.yunji.service.impl.ImFriendService;
import com.yunji.service.impl.ImGroupDetailService;
import com.yunji.service.impl.ImGroupService;
import com.yunji.utils.HttpContextUtils;
import com.yunji.utils.ResultUtil;
import com.yunji.vo.*;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Api(tags = "群组模块")
@Slf4j
@RequestMapping("/im")
@RestController
@AllArgsConstructor
public class ImGroupController {

	ObjectMapper objectMapper;
	@Autowired
	ImGroupService imGroupService;
	@Autowired
	private ImGroupDetailService imGroupDetailService;

	@Autowired
	private UserService userService;

	@Autowired
	private ImFriendService imFriendService;

	private UserMemberMapper userMemberMapper;


	@ApiOperation(value = "群创建", notes = "群创建", httpMethod = "POST")
	@RequestMapping("/groupcreate")
	@ResponseBody
	public ResponseEntity<ResultVO> groupCreate(@Valid AdvanceGroupCreateDto dto, BindingResult vresult) throws JsonProcessingException {
		if (vresult.hasErrors()) {
			log.error("群创建参数错误{}", objectMapper.writeValueAsString(vresult.getAllErrors()));
			throw new BindApiException(HttpStatus.BAD_REQUEST.value(), vresult.getAllErrors().get(0).getDefaultMessage());
		}
		log.info("创建群,参数{}", objectMapper.writeValueAsString(dto));
		ImGroupCreateVo createGroupVo = imGroupService.addGroup(dto);
		if (createGroupVo != null && createGroupVo.getCode() == 200) {
			log.info("群创建成功{}", objectMapper.writeValueAsString(createGroupVo));
			return ResponseEntity.ok(ResultUtil.success(createGroupVo));
		}
		log.info("群创建失败");
		return ResponseEntity.badRequest().body(ResultUtil.error());
	}

	@ApiOperation(value = "拉人入群", notes = "拉人入群", httpMethod = "POST")
	@RequestMapping("/groupjoin")
	@ResponseBody
	public ResponseEntity<ResultVO> joinAdvGroup(@Valid AdvanceGroupAddDto dto, BindingResult vresult) throws JsonProcessingException {
		if (vresult.hasErrors()) {
			log.error("拉人入群参数错误{}", objectMapper.writeValueAsString(vresult.getAllErrors()));
			throw new BindApiException(HttpStatus.BAD_REQUEST.value(), vresult.getAllErrors().get(0).getDefaultMessage());
		}
		log.info("拉人入群,参数{}", objectMapper.writeValueAsString(dto));
		ImGroupJoinVo joinVo = imGroupService.joinGroup(dto);
		if (joinVo != null && joinVo.getCode() == 200) {
			log.info("拉人入群成功");
			return ResponseEntity.ok(ResultUtil.success(joinVo));
		}
		log.info("拉人入群失败");
		return ResponseEntity.badRequest().body(ResultUtil.error());
	}


	@ApiOperation(value = "我加入的群列表", notes = "我加入的群列表", httpMethod = "POST")
	@RequestMapping("/myjoingrouplist")
	@ResponseBody
	public ResponseEntity<ResultVO> myJoinGroupList(@Valid AccidDto dto, BindingResult vresult) throws JsonProcessingException {
		if (vresult.hasErrors()) {
			log.error("我加入的群列表参数错误{}", objectMapper.writeValueAsString(vresult.getAllErrors()));
			throw new BindApiException(HttpStatus.BAD_REQUEST.value(), vresult.getAllErrors().get(0).getDefaultMessage());
		}
		log.info("获取我加入的群列表,参数{}", objectMapper.writeValueAsString(dto));
		List<ImGroup> myJoinList = imGroupService.myJoinGroup(dto);
		List<GroupVo> groupList = myJoinList.stream().map(e -> new GroupVo(e.getGroupUuid(), e.getTid(),
				e.getTname(), e.getAnnouncement(), e.getIntro(), e.getMagree(), e.getJoinmode(),
				e.getGroupIcon(), e.getOwner(), e.getMemberCount(), e.getCreateTime(), null,null)).collect(Collectors.toList());
		for (GroupVo vo : groupList) {
			if (vo.getMemberCount() == 0 || vo.getMemberCount() == null) {
				vo.setList(null);
			} else {
				List<ImGroupDetail> groupDetailList = imGroupDetailService.selectGroupDetailListByTid(vo.getTid());
				if (null != groupDetailList && groupDetailList.size() > 0) {
					List<String> groupDetail = groupDetailList.stream().map(e -> e.getAccid()).collect(Collectors.toList());
					Map<String, Object> groupMap = new HashMap<>();
					groupMap.put("list", groupDetail);
					List<UserMember> memberList = userMemberMapper.selectGroupByMemberId(groupMap);
					List<UserInfoVo> inforList = memberList.stream().map(e -> new UserInfoVo(e.getNickName(), e.getHeadImage(), e.getMemberUid(), e.getCountryName(), e.getCountryCode(), e.getUserMobile(), e.getJoinStatus())).collect(Collectors.toList());
					vo.setList(inforList);
				}

			}
		}
		Map<String, Object> map = this.listToMap(groupList, dto.getPageSize());
		log.info("成功获取我加入的群列表");
		return ResponseEntity.ok(ResultUtil.success(map));
	}


	//群详情及群成员列表，统计
	@ApiOperation(value = "群详情及群成员列表", notes = "群详情及群成员列表", httpMethod = "POST")
	@RequestMapping("/groupDetailMembersByTid")
	@ResponseBody
	public ResponseEntity<ResultVO> groupDetailMemberByTid(@Valid GroupIdDto dto, BindingResult vresult) throws JsonProcessingException, NotFoundException {
		if (vresult.hasErrors()) {
			log.error("群详情及群成员列表ByTid参数错误{}", objectMapper.writeValueAsString(vresult.getAllErrors()));
			throw new BindApiException(HttpStatus.BAD_REQUEST.value(), vresult.getAllErrors().get(0).getDefaultMessage());
		}
		log.info("获取群详情及群成员列表通过Tid,参数{}", objectMapper.writeValueAsString(dto));
		ImGroup group = imGroupService.selectByTid(dto.getTid());
		if (group == null) {
			throw new BindApiException(ImResultEnum.GROUP_NOT_EXISTS.getCode(), ImResultEnum.GROUP_NOT_EXISTS.getMessage());
		}
		int count = imGroupDetailService.countGroupDetailListByTid(dto.getTid());
		group.setMemberCount(count);
		GroupVo groupVo = new GroupVo();
		BeanUtils.copyProperties(group, groupVo);
		if (count == 0) {
			groupVo.setList(null);
		} else {

			HttpServletRequest request = HttpContextUtils.getHttpServletRequest();
			String token = request.getHeader("token");
			UserInfoVo userInfo = userService.getUserInfo(token);

			if (userInfo == null) {
				throw new NotFoundException("用户不存在");
			}

			List<ImGroupDetail> groupDetailList = imGroupDetailService.selectGroupDetailListByTid(dto.getTid());

			Boolean blockStatus = null;

			if (null != groupDetailList && groupDetailList.size() > 0) {
				List<String> groupDetail = new ArrayList<>();

				for(ImGroupDetail detail : groupDetailList){
					groupDetail.add(detail.getAccid());
					if (userInfo.getMemberId().equals(detail.getAccid())) {
						//当前用户是否屏蔽此群消息
						blockStatus = detail.getBlockStatus();
					}
				}

				Map<String, Object> groupMap = new HashMap<>();
				groupMap.put("list", groupDetail);
				List<UserMember> memberList = userMemberMapper.selectGroupByMemberId(groupMap);

				//查询当前用户与群友的好友关系
				List<ImFriend> friendList = imFriendService.selectMyAllRelationList(userInfo.getMemberId());
				Map<String, Object> friendMap = new HashMap<>();
				if (null != friendList && friendList.size() > 0) {

					for (ImFriend friend : friendList) {
						if (userInfo.getMemberId().equals(friend.getAccid())) {
							//此时自己作为请求者
							friendMap.put(friend.getFaccid(), friend);
						} else {
							//此时自己作为被请求者
							friendMap.put(friend.getAccid(), friend);
						}

					}
				}
				for (UserMember member : memberList) {
					if (friendMap.containsKey(member.getMemberUid())) {
						ImFriend imFriend = (ImFriend) friendMap.get(member.getMemberUid());
						if (imFriend.getType() == 1 || imFriend.getType() == 3) {
							//如果为 直接加好友 或者 同意加好友 统一设置为好友关系
							member.setJoinStatus(3);
						} else if (imFriend.getType() == 4) {
							//如果已拒绝,设置为未添加
							member.setJoinStatus(1);
						} else {
							//否则,好友请求中
							member.setJoinStatus(2);
						}
					} else {
						//没有好友关系,未添加
						member.setJoinStatus(1);
					}
				}

				List<UserInfoVo> infoList = memberList.stream().map(e -> new UserInfoVo(e.getNickName(), e.getHeadImage(), e.getMemberUid(), e.getCountryName(), e.getCountryCode(), e.getUserMobile(), e.getJoinStatus())).collect(Collectors.toList());
				groupVo.setList(infoList);
				groupVo.setBlockStatus(blockStatus);
			}
		}
		log.info("成功获取群详情及群成员列表");
		return ResponseEntity.ok(ResultUtil.success(groupVo));
	}

	@ApiOperation(value = "群详情及群成员列表", notes = "群详情及群成员列表", httpMethod = "POST")
	@RequestMapping("/groupDetailMembersByGroupId")
	@ResponseBody
	public ResponseEntity<ResultVO> groupDetailMemberByGroupId(@Valid GroupIdDto dto, BindingResult vresult) throws JsonProcessingException {
		if (vresult.hasErrors()) {
			log.error("群详情及群成员列表ByGroupId参数错误{}", objectMapper.writeValueAsString(vresult.getAllErrors()));
			throw new BindApiException(HttpStatus.BAD_REQUEST.value(), vresult.getAllErrors().get(0).getDefaultMessage());
		}
		log.info("获取群详情及群成员列表通过groupId,参数{}", objectMapper.writeValueAsString(dto));
		ImGroup group = imGroupService.selectByGoupUuid(dto.getGroupUid());
		if (group == null) {
			throw new BindApiException(ImResultEnum.GROUP_NOT_EXISTS.getCode(), ImResultEnum.GROUP_NOT_EXISTS.getMessage());
		}
		int count = imGroupDetailService.countGroupDetailListByGroupUid(dto.getGroupUid());
		group.setMemberCount(count);
		GroupVo groupVo = new GroupVo();
		BeanUtils.copyProperties(group, groupVo);
		if (count == 0) {
			groupVo.setList(null);
		} else {
			List<ImGroupDetail> groupDetailList = imGroupDetailService.selectGroupDetailListByGroupUid(dto.getGroupUid());
			if (null != groupDetailList && groupDetailList.size() > 0) {
				List<String> groupDetail = groupDetailList.stream().map(e -> e.getAccid()).collect(Collectors.toList());
				Map<String, Object> groupMap = new HashMap<>();
				groupMap.put("list", groupDetail);
				List<UserMember> memberList = userMemberMapper.selectGroupByMemberId(groupMap);
				List<UserInfoVo> inforList = memberList.stream().map(e -> new UserInfoVo(e.getNickName(), e.getHeadImage(), e.getMemberUid(), e.getCountryCode(), e.getCountryName(), e.getUserMobile(), e.getJoinStatus())).collect(Collectors.toList());
				groupVo.setList(inforList);
			}
		}
		log.info("成功获取群详情及群成员列表");
		return ResponseEntity.ok(ResultUtil.success(groupVo));
	}

	@ApiOperation(value = "群资料", notes = "群资料", httpMethod = "POST")
	@RequestMapping("/groupDetailByTid")
	@ResponseBody
	public ResponseEntity<ResultVO> groupDetailByTid(@Valid GroupIdDto dto, BindingResult vresult) throws JsonProcessingException {
		if (vresult.hasErrors()) {
			log.error("群资料ByTid参数错误{}", objectMapper.writeValueAsString(vresult.getAllErrors()));
			throw new BindApiException(HttpStatus.BAD_REQUEST.value(), vresult.getAllErrors().get(0).getDefaultMessage());
		}
		log.info("群资料通过Tid,参数{}", objectMapper.writeValueAsString(dto));
		ImGroup group = imGroupService.selectByTid(dto.getTid());
		log.info("成功获取群资料");
		return ResponseEntity.ok(ResultUtil.success(group));
	}

	@ApiOperation(value = "群资料", notes = "群资料", httpMethod = "POST")
	@RequestMapping("/groupDetailByGroupId")
	@ResponseBody
	public ResponseEntity<ResultVO> groupDetailByGroupId(@Valid GroupIdDto dto, BindingResult vresult) throws JsonProcessingException {
		if (vresult.hasErrors()) {
			log.error("群资料GroupId参数错误{}", objectMapper.writeValueAsString(vresult.getAllErrors()));
			throw new BindApiException(HttpStatus.BAD_REQUEST.value(), vresult.getAllErrors().get(0).getDefaultMessage());
		}
		log.info("群资料通过GroupId,参数{}", objectMapper.writeValueAsString(dto));
		ImGroup group = imGroupService.selectByGoupUuid(dto.getGroupUid());
		log.info("成功获取群资料");
		return ResponseEntity.ok(ResultUtil.success(group));
	}

	//解散群
	@ApiOperation(value = "解散群", notes = "解散群", httpMethod = "POST")
	@RequestMapping("/removeGroup")
	@ResponseBody
	public ResponseEntity<ResultVO> removeGroup(@Valid AdvanceGroupRemoveDto dto, BindingResult vresult) throws JsonProcessingException {
		if (vresult.hasErrors()) {
			log.error("解散群参数错误{}", objectMapper.writeValueAsString(vresult.getAllErrors()));
			throw new BindApiException(HttpStatus.BAD_REQUEST.value(), vresult.getAllErrors().get(0).getDefaultMessage());
		}
		log.info("解散群,参数{}", objectMapper.writeValueAsString(dto));
		ImCommonVo commonVo = imGroupService.removeGroup(dto);
		log.info("成功解散群");
		return ResponseEntity.ok(ResultUtil.success());
	}


	//踢人出群
	@ApiOperation(value = "踢人出群", notes = "踢人出群", httpMethod = "POST")
	@RequestMapping("/kickGroup")
	@ResponseBody
	public ResponseEntity<ResultVO> kickGroup(@Valid AdvanceGroupKickDto dto, BindingResult vresult) throws JsonProcessingException {
		if (vresult.hasErrors()) {
			log.error("踢人出群参数错误{}", objectMapper.writeValueAsString(vresult.getAllErrors()));
			throw new BindApiException(HttpStatus.BAD_REQUEST.value(), vresult.getAllErrors().get(0).getDefaultMessage());
		}
		log.info("踢人出群,参数{}", objectMapper.writeValueAsString(dto));
		ImCommonVo commonVo = imGroupService.kickGroup(dto);
		log.info("踢人成功");
		return ResponseEntity.ok(ResultUtil.success());
	}


	//编辑群资料
	@ApiOperation(value = "修改群名、编辑群资料", notes = "修改群名、编辑群资料", httpMethod = "POST")
	@RequestMapping("/updateGroup")
	@ResponseBody
	public ResponseEntity<ResultVO> updateGroup(@Valid AdvanceGroupUpdateDto dto, BindingResult vresult) throws JsonProcessingException {
		if (vresult.hasErrors()) {
			log.error("修改群名、编辑群资料参数错误{}", objectMapper.writeValueAsString(vresult.getAllErrors()));
			throw new BindApiException(HttpStatus.BAD_REQUEST.value(), vresult.getAllErrors().get(0).getDefaultMessage());
		}
		log.info("修改群名,参数{}", objectMapper.writeValueAsString(dto));
		ImCommonVo commonVo = imGroupService.updateGroup(dto);
		log.info("成功修改群名");
		return ResponseEntity.ok(ResultUtil.success());
	}


	//群信息与成员列表查询

	//获取群组详细信息

	//移交群主
	@ApiOperation(value = "移交群主", notes = "移交群主", httpMethod = "POST")
	@RequestMapping("/handOverGroup")
	@ResponseBody
	public ResponseEntity<ResultVO> handOverOwner(@Valid AdvanceGroupHandOverDto dto, BindingResult vresult) throws JsonProcessingException {
		if (vresult.hasErrors()) {
			log.error("移交群主参数错误{}", objectMapper.writeValueAsString(vresult.getAllErrors()));
			throw new BindApiException(HttpStatus.BAD_REQUEST.value(), vresult.getAllErrors().get(0).getDefaultMessage());
		}
		log.info("移交群主,参数{}", objectMapper.writeValueAsString(dto));
		ImCommonVo commonVo = imGroupService.handOverOwner(dto);
		log.info("成功移交群主");
		return ResponseEntity.ok(ResultUtil.success());
	}


	//获取某用户所加入的群信息

	//修改我在群昵称//////////////////
	@ApiOperation(value = "修改我在群昵称", notes = "修改我在群昵称", httpMethod = "POST")
	@RequestMapping("/modifyMyGroupNick")
	@ResponseBody
	public ResponseEntity<ResultVO> nickModify(@Valid AdvanceGroupNickUpdateDto dto, BindingResult vresult) throws JsonProcessingException {
		if (vresult.hasErrors()) {
			log.error("修改我在群昵称参数错误{}", objectMapper.writeValueAsString(vresult.getAllErrors()));
			throw new BindApiException(HttpStatus.BAD_REQUEST.value(), vresult.getAllErrors().get(0).getDefaultMessage());
		}
		log.info("修改我在群昵称,参数{}", objectMapper.writeValueAsString(dto));
		ImCommonVo commonVo = imGroupService.nickModify(dto);
		log.info("成功修改我在群昵称");
		return ResponseEntity.ok(ResultUtil.success());
	}

	//修改消息提醒开关

	//禁言群成员

	//主动退群
	@ApiOperation(value = "主动退群", notes = "主动退群", httpMethod = "POST")
	@RequestMapping("/leaverGroup")
	@ResponseBody
	public ResponseEntity<ResultVO> leaverGroup(@Valid AdvanceGroupLeaveDto dto, BindingResult vresult) throws JsonProcessingException {
		if (vresult.hasErrors()) {
			log.error("主动退群参数错误{}", objectMapper.writeValueAsString(vresult.getAllErrors()));
			throw new BindApiException(HttpStatus.BAD_REQUEST.value(), vresult.getAllErrors().get(0).getDefaultMessage());
		}
		log.info("主动退群,参数{}", objectMapper.writeValueAsString(dto));
		ImCommonVo commonVo = imGroupService.leaveGroup(dto);
		log.info("主动退群成功");
		return ResponseEntity.ok(ResultUtil.success());
	}
	//将群组整体禁言


	//获取群组禁言列表


	public Map<String, Object> listToMap(List<GroupVo> list, Integer pageSize) {
		Map<String, Object> map = new HashMap<String, Object>();
		Integer isEnd = 1;
		if (null != list && list.size() == (pageSize + 1)) {
			isEnd = 0;
			List<GroupVo> returnList = list.subList(0,
					list.size() > pageSize ? pageSize : list.size());
			map.put("isEnd", isEnd);
			map.put("list", returnList);
		} else {
			if (list == null) {
				list = new ArrayList<GroupVo>();
			}
			map.put("isEnd", isEnd);
			map.put("list", list);
		}
		return map;
	}


}
