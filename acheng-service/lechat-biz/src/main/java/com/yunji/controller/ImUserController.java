package com.yunji.controller;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.yunji.common.exception.BindApiException;
import com.yunji.common.vo.Result;
import com.yunji.common.vo.ResultVO;
import com.yunji.dto.*;
import com.yunji.enums.ImResultEnum;
import com.yunji.forms.RelationAddForm;
import com.yunji.model.ImReg;
import com.yunji.service.IMService;
import com.yunji.service.impl.ImEventListService;
import com.yunji.service.impl.ImFriendService;
import com.yunji.service.impl.ImRegService;
import com.yunji.utils.ResultUtil;
import com.yunji.vo.ImCommonVo;
import com.yunji.vo.ImEventListVo;
import com.yunji.vo.ImRegVo;
import com.yunji.vo.UserInfoVo;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Api(tags = "IM账号模块")
@Slf4j
@RequestMapping("/im")
@RestController
@AllArgsConstructor
public class ImUserController {


    private ObjectMapper objectMapper;
    @Autowired
    ImRegService imRegService;
    @Autowired
    ImFriendService imFriendService;
    @Autowired
    private ImEventListService imEventListService;
    @Autowired
    private IMService imService;

    @ApiOperation(value = "注册IM", notes = "注册IM用memberId", httpMethod = "POST")
    @RequestMapping("/register/{memberuuid}")
    @ResponseBody
    public ResponseEntity<ImRegVo> registerByid(@PathVariable(value = "memberuuid", required = true) String memberuuid) {
        log.info("IM注册通过memberuuid,参数{}", memberuuid);
        ImRegVo regVo = imRegService.registerImUser(memberuuid);
        if (null != regVo) {
            if (regVo.getCode() == 200) {
                log.info("注册成功");
            }
            return ResponseEntity.ok(regVo);
        }
        log.info("注册失败");
        return ResponseEntity.badRequest().body(regVo);
    }

    @ApiOperation(value = "注册IM", notes = "注册IM,带昵称,用户附属信息", httpMethod = "POST")
    @PostMapping("/registername")
    @ResponseBody
    public ResponseEntity<ImRegVo> register(@RequestBody @Valid ImUserDto dto, BindingResult vresult) throws JsonProcessingException {
        if (vresult.hasErrors()) {
            log.error("注册IM参数错误{}", objectMapper.writeValueAsString(vresult.getAllErrors()));
            throw new BindApiException(HttpStatus.BAD_REQUEST.value(), vresult.getAllErrors().get(0).getDefaultMessage());
        }
        log.info("IM注册,参数{}", objectMapper.writeValueAsString(dto));
        ImRegVo regVo = imRegService.registerImUser(dto);
        if (null != regVo) {
            if (regVo.getCode() == 200) {
                log.info("IM注册成功");
            }
            return ResponseEntity.ok(regVo);

        }
        log.info("IM注册失败");
        return ResponseEntity.badRequest().body(regVo);
    }

    @ApiOperation(value = "搜索用户加好友", httpMethod = "POST")
    @RequestMapping("/addfriendsearch")
    @ResponseBody
    public ResponseEntity<ResultVO> addfriendsearch(@Valid SearchDto dto, BindingResult vresult) throws JsonProcessingException {
        if (vresult.hasErrors()) {
            log.error("搜索用户加好友参数{}", objectMapper.writeValueAsString(vresult.getAllErrors()));
            throw new BindApiException(HttpStatus.BAD_REQUEST.value(), vresult.getAllErrors().get(0).getDefaultMessage());
        }
        log.info("搜索用户加好友");
        List<ImReg> regList = imRegService.searchAddFriend(dto);
//		Map<String,Object> map=listToMap(regList, dto.getPageSize());

        Map<String, Object> map = new HashMap<String, Object>();
        map.put("list", regList);

        log.info("搜索用户加好友列表返回");
        return ResponseEntity.ok(ResultUtil.success(map));
    }

    @ApiOperation(value = "添加好友", httpMethod = "POST")
    @RequestMapping("/addfriend")
    @ResponseBody
    public ResponseEntity<ResultVO> addFriend(@Valid RelationAddForm form, BindingResult vresult) throws JsonProcessingException {
        if (vresult.hasErrors()) {
            log.error("添加好友参数{}", objectMapper.writeValueAsString(vresult.getAllErrors()));
            throw new BindApiException(HttpStatus.BAD_REQUEST.value(), vresult.getAllErrors().get(0).getDefaultMessage());
        }
        RelationAddDto dto = new RelationAddDto();
        BeanUtils.copyProperties(form, dto);
        log.info("添加好友");
        ImCommonVo commonVo = imFriendService.addFriend(dto);
        if (commonVo != null) {
            log.info("成功添加好友");
            boolean flag = imService.sendAttachMessage(ImSendAttachMessageDto.builder()
                    .msgType(ImSendAttachMessageDto.MsgType.POINT_TO_POINT)
                    .topic(ImSendAttachMessageDto.Topic.TYPE_ADD_FRIEND)
                    .body(ImSendAttachMessageDto.successBody())
                    .fromAccId(form.getAccid())
                    .toId(form.getFaccid())
                    .build());
            if(flag){
                log.info("发送消息成功，发送者：{} -> 接受者：{}", form.getAccid(), form.getFaccid());
            }else{
                log.info("发送消息失败，发送者：{} -> 接受者：{}", form.getAccid(), form.getFaccid());
            }
            return ResponseEntity.ok(ResultUtil.success());
        }
        log.info("添加好友失败");
        return ResponseEntity.ok(ResultUtil.error());
    }

    @ApiOperation(value = "好友通讯录", notes = "好友通讯录", httpMethod = "POST")
    @RequestMapping("/myfriendList")
    @ResponseBody
    public ResponseEntity<ResultVO> myfriendList(@Valid AccidDto dto, BindingResult vresult) throws JsonProcessingException {
        if (vresult.hasErrors()) {
            log.error("好友通讯录参数{}", objectMapper.writeValueAsString(vresult.getAllErrors()));
            throw new BindApiException(HttpStatus.BAD_REQUEST.value(), vresult.getAllErrors().get(0).getDefaultMessage());
        }
        log.info("好友通讯录");
        List<UserInfoVo> friendList = imFriendService.myFriendList(dto);
        Map<String, Object> map = this.listToMap(friendList, dto.getPageSize());
        log.info("成功获取好友通讯录列表");
        return ResponseEntity.ok(ResultUtil.success(map));
    }

    @ApiOperation(value = "我的IM账号信息", notes = "我的IM账号信息", httpMethod = "POST")
    @RequestMapping("/myImRegInfo/{memberuuid}")
    @ResponseBody
    public ResponseEntity<ResultVO> myImRegInfo(@PathVariable(value = "memberuuid", required = true) String memberuuid) {
        log.info("获取我的IM账号信息memberid={}", memberuuid);
        ImReg imReg = imRegService.selectByMemberUuid(memberuuid);
        log.info("成功获取我的IM信息");
        return ResponseEntity.ok(ResultUtil.success(imReg));
    }


    @ApiOperation(value = "删除好友", notes = "删除好友", httpMethod = "POST")
    @RequestMapping("/deleteFriend")
    @ResponseBody
    public ResponseEntity<ResultVO> deleteFriend(@Valid RelationDeleteDto dto, BindingResult vresult) throws JsonProcessingException {
        if (vresult.hasErrors()) {
            log.error("删除好友参数{}", objectMapper.writeValueAsString(vresult.getAllErrors()));
            throw new BindApiException(HttpStatus.BAD_REQUEST.value(), vresult.getAllErrors().get(0).getDefaultMessage());
        }
        log.info("删除好友,参数{}", objectMapper.writeValueAsString(dto));
        ImCommonVo commonVo = imFriendService.deleteFriend(dto);

		if (commonVo.getCode() == 200) {
			log.info("删除好友成功");
			return ResponseEntity.ok(ResultUtil.success());
		}
		log.info("删除好友失败");
		return ResponseEntity.badRequest().body(ResultUtil.error());

	}

    /////////////////我的好友搜索//////////////
    @ApiOperation(value = "搜索我的好友", httpMethod = "POST")
    @RequestMapping("/searchMyFriend")
    @ResponseBody
    public ResponseEntity<ResultVO> searchMyFriend(@Valid SearchFriendDto dto, BindingResult vresult) throws JsonProcessingException {
        if (vresult.hasErrors()) {
            log.error("搜索我的好友参数{}", objectMapper.writeValueAsString(vresult.getAllErrors()));
            throw new BindApiException(HttpStatus.BAD_REQUEST.value(), vresult.getAllErrors().get(0).getDefaultMessage());
        }
        log.info("搜索我的好友,参数{}", objectMapper.writeValueAsString(dto));
        List<UserInfoVo> searchList = imFriendService.searchMyFriendList(dto);
        Map<String, Object> map = listToMap(searchList, dto.getPageSize());

//		 Map<String, Object> map = new HashMap<String, Object>();
//		 map.put("list", searchList);
		log.info("搜索我的好友返回列表");
		return ResponseEntity.ok(ResultUtil.success(map));
	}

    //好友申请列表
    @ApiOperation(value = "好友申请列表", httpMethod = "POST")
    @RequestMapping("/friendApplyList")
    @ResponseBody
    public ResponseEntity<ResultVO> myFriendApply(@Valid AccidDto dto, BindingResult vresult) throws JsonProcessingException {
        if (vresult.hasErrors()) {
            log.error("好友申请列表参数{}", objectMapper.writeValueAsString(vresult.getAllErrors()));
            throw new BindApiException(HttpStatus.BAD_REQUEST.value(), vresult.getAllErrors().get(0).getDefaultMessage());
        }
        log.info("好友申请列表,参数{}", objectMapper.writeValueAsString(dto));
        Map<String, Object> map = imFriendService.listFriendApply(dto);
        log.info("好友申请列表获取成功");
		return ResponseEntity.ok(ResultUtil.success(map));
	}

    //好友申请统计
    @ApiOperation(value = "好友申请统计", httpMethod = "POST")
    @RequestMapping("/friendApplyCount")
    @ResponseBody
    public ResponseEntity<ResultVO> friendApplyCount(@Valid FriendApplyCountDto dto, BindingResult vresult) throws JsonProcessingException {
        if (vresult.hasErrors()) {
            log.error("好友申请统计参数{}", objectMapper.writeValueAsString(vresult.getAllErrors()));
            throw new BindApiException(HttpStatus.BAD_REQUEST.value(), vresult.getAllErrors().get(0).getDefaultMessage());
        }
        Result<Integer> result = new Result<Integer>();
        log.info("好友申请统计,参数{}", objectMapper.writeValueAsString(dto));
        int count = imFriendService.countMyFriendApply(dto.getAccid());
		log.info("好友申请统计获取成功");
		return ResponseEntity.ok(ResultUtil.success(count));
	}

    //修改好友申请状态，同意拒绝
    @ApiOperation(value = "修改好友申请", httpMethod = "POST")
    @RequestMapping("/updateFriendApply")
    @ResponseBody
    public ResponseEntity<ResultVO> updateFriendApply(@Valid RelationAddForm form, BindingResult vresult) throws JsonProcessingException {
        if (vresult.hasErrors()) {
            log.error("修改好友申请错误列表{}", objectMapper.writeValueAsString(vresult.getAllErrors()));
            throw new BindApiException(HttpStatus.BAD_REQUEST.value(), vresult.getAllErrors().get(0).getDefaultMessage());
        }
        RelationAddDto dto = new RelationAddDto();
        BeanUtils.copyProperties(form, dto);
        log.info("修改好友申请,参数{}", objectMapper.writeValueAsString(dto));
		int count = imFriendService.handleApply(dto);
		if (count > 0) {
			log.info("修改好友申请成功");
			return ResponseEntity.ok(ResultUtil.success());
		}
		log.info("修改好友申请失败");
		return ResponseEntity.badRequest().body(ResultUtil.error());
	}


    //好友消息事件添加
    @ApiOperation(value = "好友消息事件添加", httpMethod = "POST")
    @RequestMapping("/friendEventAdd")
    @ResponseBody
    public ResponseEntity<ResultVO> friendEventAdd(@Valid ImEventListDto dto, BindingResult vresult) throws JsonProcessingException {
        if (vresult.hasErrors()) {
            log.error("好友消息事件添加错误列表{}", objectMapper.writeValueAsString(vresult.getAllErrors()));
            throw new BindApiException(HttpStatus.BAD_REQUEST.value(), vresult.getAllErrors().get(0).getDefaultMessage());
        }
        log.info("好友消息事件添加,参数{}", objectMapper.writeValueAsString(dto));
        int count = imEventListService.addEvent(dto);
        if (count > 0) {
			ImCommonVo commonVo = new ImCommonVo();
			commonVo.setCode(200);
			log.info("好友消息事件添加成功");
			return ResponseEntity.ok(ResultUtil.success());
		} else {
			log.error("消息列表添加失败code={}", ImResultEnum.EVENT_LIST_ADD_ERROR.getCode());
			throw new BindApiException(ImResultEnum.EVENT_LIST_ADD_ERROR.getCode(), ImResultEnum.EVENT_LIST_ADD_ERROR.getMessage());
		}


	}

    //好友消息事件查询
    @ApiOperation(value = "好友消息事件列表", httpMethod = "POST")
    @RequestMapping("/friendEventList")
    @ResponseBody
    public ResponseEntity<ResultVO> eventList(@Valid ImEventListDto dto, BindingResult vresult) throws JsonProcessingException {
        if (vresult.hasErrors()) {
            log.error("好友消息事件列表错误{}", objectMapper.writeValueAsString(vresult.getAllErrors()));
            throw new BindApiException(HttpStatus.BAD_REQUEST.value(), vresult.getAllErrors().get(0).getDefaultMessage());
        }
        log.info("好友消息事件列表,参数{}", objectMapper.writeValueAsString(dto));
        List<ImEventListVo> eventVo = imEventListService.selectMyEventList(dto);
        log.info("成功获取好友消息事件列表");
		return ResponseEntity.ok(ResultUtil.success(eventVo));


	}
	//添加备注


	//	public Map<String,Object> listToMap(List<ImReg>list,Integer pageSize){
//
//		Map<String, Object> map = new HashMap<String, Object>();
//		Integer isEnd = 1;
//		if (null != list && list.size() == (pageSize + 1)) {
//			isEnd = 0;
//			List<ImReg> returnList = list.subList(0,
//					list.size() > pageSize ? pageSize : list.size());
//			map.put("isEnd", isEnd);
//			map.put("list", returnList);
//		}else {
//			if(list==null) {
//			list=new ArrayList<ImReg>();
//			}
//			map.put("isEnd", isEnd);
//			map.put("list", list);
//		}
//
//		return map;
//	}
	public Map<String, Object> listToMap(List list, Integer pageSize) {

		Map<String, Object> map = new HashMap<String, Object>();
		Integer isEnd = 1;
		if (null != list && list.size() == (pageSize + 1)) {
			isEnd = 0;
			List returnList = list.subList(0,
					list.size() > pageSize ? pageSize : list.size());
			map.put("isEnd", isEnd);
			map.put("list", returnList);
		} else {
			if (list == null) {
				list = new ArrayList();
			}
			map.put("isEnd", isEnd);
			map.put("list", list);
		}

		return map;
	}




}
