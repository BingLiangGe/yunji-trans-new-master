package com.yunji.service.impl;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.alibaba.fastjson.JSONObject;
import com.yunji.common.exception.BindApiException;
import com.yunji.config.NetEaseConfig;
import com.yunji.dto.ImUserGetRelationDto;
import com.yunji.dto.RelationAddDto;
import com.yunji.dto.RelationDeleteDto;
import com.yunji.dto.RelationSelectBlackListDto;
import com.yunji.dto.RelationSetBlackListDto;
import com.yunji.dto.RelationUpdateFriendInfoDto;
import com.yunji.service.ImRelationService;
import com.yunji.utils.HttpResult;
import com.yunji.utils.HttpUtil;
import com.yunji.utils.JsonUtils;
import com.yunji.utils.NeteaseCheckSumUtil;
import com.yunji.vo.ImBlackMuteListVo;
import com.yunji.vo.ImCommonVo;
import com.yunji.vo.ImFriendListVo;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class ImRelationServiceImpl implements ImRelationService {

    @Autowired
    private NetEaseConfig netEaseConfig;

    /**
     * 添加好友
     *
     * @param dto
     * @return
     */
    @Override
    public ImCommonVo addFriend(RelationAddDto dto) {
        HttpResult httpResult = null;
        try {
            // 设置请求的参数
            Map<String, String> map = JsonUtils.obj2map(dto);
            httpResult = HttpUtil.getInstance().post(dto.getUrl(), "utf-8", map, this.buildHeaderParams());
            if (httpResult.getOK()) {
                String content = httpResult.getContent();
                log.info("content=" + content);
                ImCommonVo common = JSONObject.parseObject(content, ImCommonVo.class);

                return common;

            } else {
                log.info("返回状态不对=" + httpResult.getStateCode());
                throw new BindApiException(httpResult.getStateCode(), "网易云失败");
            }

        } catch (Exception e) {
            e.printStackTrace();
            log.error(e.getMessage());
            throw new BindApiException(httpResult.getStateCode(), "网易云失败");
        }
    }

    /**
     * 更新好友信息
     *
     * @param dto
     * @return
     */
    @Override
    public ImCommonVo updateFriendInfo(RelationUpdateFriendInfoDto dto) {
        HttpResult httpResult = null;
        try {
            // 设置请求的参数
            Map<String, String> map = JsonUtils.obj2map(dto);
            httpResult = HttpUtil.getInstance().post(dto.getUrl(), "utf-8", map, this.buildHeaderParams());
            if (httpResult.getOK()) {
                String content = httpResult.getContent();
                log.info("content=" + content);
                ImCommonVo common = JSONObject.parseObject(content, ImCommonVo.class);

                return common;

            } else {
                log.info("返回状态不对=" + httpResult.getStateCode());
                throw new BindApiException(httpResult.getStateCode(), "网易云失败");
            }

        } catch (Exception e) {
            e.printStackTrace();
            log.error(e.getMessage());
            throw new BindApiException(httpResult.getStateCode(), "网易云失败");
        }
    }

    /**
     * 移除好友
     *
     * @param dto
     * @return
     */
    @Override
    public ImCommonVo removeFriend(RelationDeleteDto dto) {
        HttpResult httpResult = null;
        try {
            // 设置请求的参数
            Map<String, String> map = JsonUtils.obj2map(dto);
            httpResult = HttpUtil.getInstance().post(dto.getUrl(), "utf-8", map, this.buildHeaderParams());
            if (httpResult.getOK()) {
                String content = httpResult.getContent();
                log.info("content=" + content);
                ImCommonVo common = JSONObject.parseObject(content, ImCommonVo.class);

                return common;

            } else {
                log.info("返回状态不对=" + httpResult.getStateCode());
                throw new BindApiException(httpResult.getStateCode(), "网易云失败");
            }

        } catch (Exception e) {
            e.printStackTrace();
            log.error(e.getMessage());
            throw new BindApiException(httpResult.getStateCode(), "网易云失败");
        }
    }

    /**
     * 获取好友关系
     *
     * @param dto
     * @return
     */
    @Override
    public ImFriendListVo getFriendRelation(ImUserGetRelationDto dto) {
        HttpResult httpResult = null;
        try {
            // 设置请求的参数
//				Map<String,String> map=	JsonUtils.obj2map(dto);
            httpResult = HttpUtil.getInstance().post(dto.getUrl(), "utf-8", dto.buildParams(), this.buildHeaderParams());
            if (httpResult.getOK()) {
                String content = httpResult.getContent();
                log.info("content=" + content);
                ImFriendListVo friendList = JSONObject.parseObject(content, ImFriendListVo.class);

                return friendList;

            } else {
                log.info("返回状态不对=" + httpResult.getStateCode());
                throw new BindApiException(httpResult.getStateCode(), "网易云失败");
            }

        } catch (Exception e) {
            e.printStackTrace();
            log.error(e.getMessage());
            throw new BindApiException(httpResult.getStateCode(), "网易云失败");
        }


    }

    /**
     * @param dto
     * @return
     */
    @Override
    public ImCommonVo setSpecialRelation(RelationSetBlackListDto dto) {
        HttpResult httpResult = null;
        try {
            // 设置请求的参数
            Map<String, String> map = JsonUtils.obj2map(dto);
            httpResult = HttpUtil.getInstance().post(dto.getUrl(), "utf-8", map, this.buildHeaderParams());
            if (httpResult.getOK()) {
                String content = httpResult.getContent();
                log.info("content=" + content);
                ImCommonVo common = JSONObject.parseObject(content, ImCommonVo.class);

                return common;

            } else {
                log.info("返回状态不对=" + httpResult.getStateCode());
                throw new BindApiException(httpResult.getStateCode(), "网易云失败");
            }

        } catch (Exception e) {
            e.printStackTrace();
            log.error(e.getMessage());
            throw new BindApiException(httpResult.getStateCode(), "网易云失败");
        }
    }

    @Override
    public ImBlackMuteListVo listBlackAndMuteList(RelationSelectBlackListDto dto) {
        HttpResult httpResult = null;
        try {
            // 设置请求的参数
            Map<String, String> map = JsonUtils.obj2map(dto);
            httpResult = HttpUtil.getInstance().post(dto.getUrl(), "utf-8", map, this.buildHeaderParams());
            if (httpResult.getOK()) {
                String content = httpResult.getContent();
                log.info("content=" + content);
                ImBlackMuteListVo common = JSONObject.parseObject(content, ImBlackMuteListVo.class);

                return common;

            } else {
                log.info("返回状态不对=" + httpResult.getStateCode());
                throw new BindApiException(httpResult.getStateCode(), "网易云失败");
            }

        } catch (Exception e) {
            e.printStackTrace();
            log.error(e.getMessage());
            throw new BindApiException(httpResult.getStateCode(), "网易云失败");
        }

    }

    private Map<String, String> buildHeaderParams() {
        Map<String, String> params = new HashMap<String, String>();


        String nonce = UUID.randomUUID().toString();
        String curTime = String.valueOf((new Date()).getTime() / 1000L);
//			String checkSum = NeteaseCheckSumUtil.getCheckSum("8f851752e61d", nonce ,curTime);//参考 计算CheckSum的java代码
        // 设置请求的header
//			params.put("AppKey", "49aae6ce1c738c1d80aab6e5c09a1a7a");

        String checkSum = NeteaseCheckSumUtil.getCheckSum(netEaseConfig.getImAppSecret(), nonce, curTime);//参考 计算CheckSum的java代码
        // 设置请求的header
        params.put("AppKey", netEaseConfig.getImAppkey());
        params.put("Nonce", nonce);
        params.put("CurTime", curTime);
        params.put("CheckSum", checkSum);
        params.put("Content-Type", "application/x-www-form-urlencoded;charset=utf-8");
        return params;
    }

    public static void main(String[] args) {
        ImRelationServiceImpl relation = new ImRelationServiceImpl();

//		 ImUserRelationAddDto add=new ImUserRelationAddDto();
//		 add.setAccid("869296030000172");
//		 add.setFaccid("2222");
//		 add.setType("1");
//		 add.setMsg("我是xxx");
//		 relation.addFriend(add);
//		 
//		 ImUserRelationAddDto add2=new ImUserRelationAddDto();
//		 add2.setAccid("869296030000172");
//		 add2.setFaccid("1111");
//		 add2.setType("3");
//		 add2.setMsg("我是xxx");
//		 relation.addFriend(add2);


//		 ImUserRelationDeleteDto remove=new ImUserRelationDeleteDto();
//		 remove.setAccid("869296030000172");
//		 remove.setFaccid("2222");
//		 remove.setIsDeleteAlias("true");
//		 
//		 relation.removeFriend(remove);


//		 ImUserRelationSetBlackListDto black=new ImUserRelationSetBlackListDto();
//		 black.setAccid("869296030000172");
//		 black.setTargetAcc("1111");
//		 black.setRelationType("1");
//		 black.setValue("1");
//		 relation.setSpecialRelation(black);

//		 ImUserGetRelationDto get=new ImUserGetRelationDto();
//		 get.setAccid("869296030000172");
//		 get.setUpdatetime(1506652312445L);
//		 relation.getFriendRelation(get);

        RelationSelectBlackListDto blackList = new RelationSelectBlackListDto();
        blackList.setAccid("869296030000172");
        relation.listBlackAndMuteList(blackList);

    }


}
