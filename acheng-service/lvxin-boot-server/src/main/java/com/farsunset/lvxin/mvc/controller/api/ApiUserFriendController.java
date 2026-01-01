package com.farsunset.lvxin.mvc.controller.api;

import com.alibaba.fastjson.JSONObject;
import com.farsunset.lvxin.cim.push.DefaultMessagePusher;
import com.farsunset.lvxin.model.*;
import com.farsunset.lvxin.model.dto.BaseResult;
import com.farsunset.lvxin.model.dto.req.EditFriendInfoDTO;
import com.farsunset.lvxin.model.dto.req.FriendApplyDTO;
import com.farsunset.lvxin.model.dto.req.HandleApplyFriendDTO;
import com.farsunset.lvxin.model.vo.CheckFriendVO;
import com.farsunset.lvxin.mvc.annotation.TokenAccount;
import com.farsunset.lvxin.service.UserFriendApplyService;
import com.farsunset.lvxin.service.UserFriendService;
import com.farsunset.lvxin.service.UserService;
import com.farsunset.lvxin.util.Constants;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 用户好友相关接口
 */
@RestController
@RequestMapping("/api/friend")
public class ApiUserFriendController {

    @Resource
    private UserFriendService userFriendService;

    @Autowired
    private UserService userService;

    @Autowired
    private UserFriendApplyService userFriendApplyService;


    @Resource
    private DefaultMessagePusher defaultMessagePusher;

    /**
     * 查询所有好友列表
     *
     * @param account
     * @return
     */
    @GetMapping("/findAllFriendList")
    public BaseResult findAllFriendList(@TokenAccount String account) {
        User user = userService.get(account);
        if (null == user) {
            return BaseResult.make(HttpStatus.NOT_FOUND.value());
        }
        BaseResult result = new BaseResult();
        if (user.getIsCompany()) {
            //企业用户,查询所有企业好友，查询所有企业成员
            List<User> userList = userService.getUserListByCode(user.getCode());
            result.setDataList(userList);
            if (user.getCanAddAll()) {
                List<UserFriend> allFriendList = userFriendService.findAllFriendList(user.getAccount(), user.getTbSuffix());
                result.setData(allFriendList);
            }
        } else {
            List<UserFriend> allFriendList = userFriendService.findAllFriendList(user.getAccount(), user.getTbSuffix());
            result.setData(allFriendList);
//            UserFriend::getFriendAcct, UserFriend.class,/
            Map<String, UserFriend> userFriendMap = allFriendList.stream().collect(Collectors.toMap(UserFriend::getFriendAcct, uf -> {
                return uf;
            }));
            List<User> userList = userService.getUserList(allFriendList.stream().map(UserFriend::getFriendAcct).collect(Collectors.toList()));
            if (CollectionUtils.isNotEmpty(userList)) {
                List<UserFriendVo> userFriendVos = userList.stream().map(u -> {
                    UserFriendVo userFriendVo = JSONObject.parseObject(JSONObject.toJSONString(u), UserFriendVo.class);
                    if (userFriendMap.size() > 0) {
                        userFriendVo.setRemark(userFriendMap.get(userFriendVo.getAccount()).getRemark());
                        userFriendVo.setRemind(userFriendMap.get(userFriendVo.getAccount()).getRemind());
                    }
                    return userFriendVo;
                }).collect(Collectors.toList());
                result.setData(userFriendVos);
            }
        }
        return result;
    }

    /**
     * 添加查找 仅限于非企业用户
     */
    @GetMapping("/findFriend/{friendAccount}")
    public BaseResult findFriendByFriendAccount(@PathVariable("friendAccount") String friendAccount) {
        String account = "15900000003";
        User user = userService.get(account);
        if (null == user) {
            return BaseResult.make(HttpStatus.NOT_FOUND.value());
        }
        if (!user.getCanAddAll()) {
            return BaseResult.make(HttpStatus.FORBIDDEN.value());
        }
        if (friendAccount.equals(account)) {
            return BaseResult.make();
        }
        User friendUser = userService.queryFriendUserByAccount(friendAccount);
        if (null == friendUser) {
            return BaseResult.make(HttpStatus.NOT_FOUND.value());
        }
        int addStatus = 0;
        boolean hasFriend = userFriendService.checkHasFriend(friendAccount, account, user.getTbSuffix());
        if (hasFriend) {
            addStatus = 2;
        } else {
            UserFriendApply apply = userFriendApplyService.queryFriendApply(account, friendAccount);
            if (null != apply) {
                Integer status = apply.getStatus();
                if (2 == status) {
                    addStatus = 0;
                } else {
                    addStatus = status;
                }
            }
        }
        JSONObject res = JSONObject.parseObject(JSONObject.toJSONString(friendUser));
        res.put("addStatus", addStatus);
        BaseResult result = new BaseResult();
        result.setData(res);
        return result;
    }

    /**
     * 检查是否为好友
     */
    @GetMapping("/checkFriend/{friendAccount}")
    public BaseResult checkFriendByFriendAccount(@PathVariable("friendAccount") String friendAccount, @TokenAccount String account) {
        BaseResult result = BaseResult.make(HttpStatus.OK.value());
        CheckFriendVO checkFriendVO = new CheckFriendVO();
        //检查者
        User owner = userService.get(account);
        if (null == owner) {
            return BaseResult.make(HttpStatus.NOT_FOUND.value());
        }
        if (!owner.getCanAddAll()) {
            return BaseResult.make(HttpStatus.FORBIDDEN.value());
        }
        if (friendAccount.equals(account)) {
            result.setMessage("不能添加自己为好友！");
            result.setCode(HttpStatus.BAD_REQUEST.value());
            return result;
        }

        //检查好友是否存在
        User friendUser = userService.queryFriendUserByAccount(friendAccount);
        if (null == friendUser) {
            return BaseResult.make(HttpStatus.NOT_FOUND.value());
        }

        //检查好友是否为统一组织，且是企业组织
        if (owner.getCode().equals(friendUser.getCode()) && owner.getIsCompany()) {
            result.setMessage("已是好友！");
            checkFriendVO.setOpStatus(2);
            checkFriendVO.setFriendDetail(friendUser);
            return result;
        }

        if (!friendUser.getCanAddAll()) {
            result.setMessage("该账号拒绝被添加好友！");
            result.setCode(HttpStatus.FORBIDDEN.value());
            return result;
        }

        //申请状态（0：可添加好友，1：已申请，2：已通过，3：已拒绝）
        int addStatus = 0;
        UserFriendApply apply = userFriendApplyService.queryFriendApply(account, friendAccount);
        if (null != apply) {
            addStatus = apply.getStatus();
        }
        boolean hasFriend = userFriendService.checkHasFriend(friendAccount, account, owner.getTbSuffix());
        if (hasFriend) {
            addStatus = 2;
        }
        checkFriendVO.setOpStatus(addStatus);
        checkFriendVO.setFriendDetail(friendUser);
        result.setData(checkFriendVO);
        return result;
    }

    /**
     * 添加好友
     */
    @GetMapping("/addFriend/{friendAccount}")
    public BaseResult addFriend(@PathVariable("friendAccount") String friendAccount, @TokenAccount String account) {
        User user = userService.get(account);
        if (null == user) {
            return BaseResult.make(HttpStatus.NOT_FOUND.value());
        }
        if (!user.getCanAddAll()) {
            BaseResult make = BaseResult.make(HttpStatus.FORBIDDEN.value());
            make.setMessage("没有权限添加好友");
            return make;
        }
        if (friendAccount.equals(account)) {
            return BaseResult.make(HttpStatus.NOT_FOUND.value());
        }
        User friendUser = userService.get(friendAccount);
        if (null == friendUser) {
            BaseResult make = BaseResult.make(HttpStatus.NOT_FOUND.value());
            make.setMessage("好友账号不存在");
            return make;
        }
        boolean hasFriend = userFriendService.checkHasFriend(friendAccount, account, user.getTbSuffix());
        if (hasFriend) {
            BaseResult make = BaseResult.make(HttpStatus.BAD_REQUEST.value());
            make.setMessage("好友账号已存在，不能重复添加!");
            return make;
        }
        UserFriendApply oldApply = userFriendApplyService.queryFriendApplyWithStatus(friendAccount, account, 1);
        if (null != oldApply) {
            BaseResult make = BaseResult.make(HttpStatus.BAD_REQUEST.value());
            make.setMessage("已申请添加好友，不能重复申请!");
            return make;
        }
        //添加好友申请
        UserFriendApply apply = userFriendApplyService.addFriendApply(friendAccount, account);
        BaseResult result = new BaseResult();
        result.setData(apply);
        Message message = new Message();
        message.setAction(Constants.MessageAction.ACTION_66);
        message.setReceiver(friendAccount);
        message.setExtra(account);
        message.setTitle("好友添加申请");
        message.setContent(String.format("%s 申请添加为好友", account));
        message.setSender(Constants.SYSTEM);
        defaultMessagePusher.push(message);
        return result;
    }

    /**
     * 处理好友申请
     */
    @PostMapping("/handleApplyFriend")
    public BaseResult handleApplyFriend(@RequestBody HandleApplyFriendDTO dto, @TokenAccount String account) {
        UserFriendApply apply = userFriendApplyService.getApplyById(dto.getApplyId());
        if (null == apply) {
            return BaseResult.make(HttpStatus.NOT_FOUND.value());
        }
        if (!account.equals(apply.getFriendAcct())) {
            BaseResult make = BaseResult.make(HttpStatus.BAD_REQUEST.value());
            make.setMessage("账号不正确！");
            return make;
        }
        Integer status = apply.getStatus();
        if (1 != status) {
            BaseResult make = BaseResult.make(HttpStatus.BAD_REQUEST.value());
            make.setMessage("申请状态不正确！");
            return make;
        }
        apply.setStatus(dto.getStatus());
        boolean result = userFriendService.addFriend(apply);
        if (!result) {
            return BaseResult.make(HttpStatus.BAD_REQUEST.value());
        }
        Message message = new Message();
        if (2 == dto.getStatus()) {
            message.setAction(Constants.MessageAction.ACTION_67);
        } else {
            message.setAction(Constants.MessageAction.ACTION_68);
        }
        message.setReceiver(apply.getApplyAcct());
        message.setExtra(apply.getFriendAcct());
        message.setTitle("好友处理结果");
        message.setSender(Constants.SYSTEM);
        defaultMessagePusher.push(message);
        return BaseResult.make();
    }

    /**
     * 查询添加申请/申请好友列表
     */
    @GetMapping("/queryAddOrApplyFriendList")
    public BaseResult queryAddOrApplyFriendList(@TokenAccount String account) {
        FriendApplyDTO dto = userFriendApplyService.queryAddOrApplyFriendList(account);
        BaseResult result = new BaseResult();
        result.setData(dto);
        return result;
    }

    /**
     * 删除好友
     */
    @GetMapping("/delFriend/{friendAccount}")
    public BaseResult delFriend(@PathVariable("friendAccount") String friendAccount, @TokenAccount String account) {
        User user = userService.get(account);
        if (null == user) {
            return BaseResult.make(HttpStatus.NOT_FOUND.value());
        }
        User friendUser = userService.get(friendAccount);
        if (null == friendUser) {
            return BaseResult.make(HttpStatus.NOT_FOUND.value());
        }
        if (!user.getCanAddAll()) {
            return BaseResult.make(HttpStatus.FORBIDDEN.value());
        }
        Boolean result = userFriendService.delFriend(user, friendUser);
        if (result) {
            return BaseResult.make();
        }
        return BaseResult.make(HttpStatus.NOT_FOUND.value());
    }

    /**
     * 修改备注及屏蔽消息
     */
    @PostMapping("/editFriendInfo")
    public BaseResult editFriendInfo(@RequestBody EditFriendInfoDTO dto, @TokenAccount String account) {
        User user = userService.get(account);
        if (null == user) {
            return BaseResult.make(HttpStatus.NOT_FOUND.value());
        }
        if (StringUtils.isBlank(dto.getFriendAccount())) {
            return BaseResult.make(HttpStatus.NOT_FOUND.value());
        }
        if (StringUtils.isBlank(dto.getRemark()) && null == dto.getIsRemind()) {
            return BaseResult.make(HttpStatus.BAD_REQUEST.value());
        }
        Boolean result = userFriendService.editFriendInfo(dto, account, user.getTbSuffix());
        if (result) {
            return BaseResult.make();
        }
        return BaseResult.make(HttpStatus.NOT_FOUND.value());
    }


}
