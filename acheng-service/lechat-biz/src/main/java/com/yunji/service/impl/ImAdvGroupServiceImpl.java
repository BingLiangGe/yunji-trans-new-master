package com.yunji.service.impl;

import java.util.Date;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.alibaba.fastjson.JSONObject;
import com.yunji.common.base.BaseService;
import com.yunji.common.exception.BindApiException;
import com.yunji.config.NetEaseConfig;
import com.yunji.dto.AdvanceGroupAddDto;
import com.yunji.dto.AdvanceGroupAddMgrDto;
import com.yunji.dto.AdvanceGroupCreateDto;
import com.yunji.dto.AdvanceGroupDetailDto;
import com.yunji.dto.AdvanceGroupGetJoinGroupDto;
import com.yunji.dto.AdvanceGroupGetMuteListDto;
import com.yunji.dto.AdvanceGroupHandOverDto;
import com.yunji.dto.AdvanceGroupKickDto;
import com.yunji.dto.AdvanceGroupMsgRemindDto;
import com.yunji.dto.AdvanceGroupMuteAllDto;
import com.yunji.dto.AdvanceGroupMuteListDto;
import com.yunji.dto.AdvanceGroupNickUpdateDto;
import com.yunji.dto.AdvanceGroupQueryDto;
import com.yunji.dto.AdvanceGroupRemoveDto;
import com.yunji.dto.AdvanceGroupRemoveMgrDto;
import com.yunji.dto.AdvanceGroupLeaveDto;
import com.yunji.dto.AdvanceGroupUpdateDto;
import com.yunji.service.IMAdvGroupService;
import com.yunji.utils.HttpResult;
import com.yunji.utils.HttpUtil;
import com.yunji.utils.NeteaseCheckSumUtil;
import com.yunji.vo.ImCommonVo;
import com.yunji.vo.ImGetJoinInfoVo;
import com.yunji.vo.ImGroupCreateVo;
import com.yunji.vo.ImGroupDetailVo;
import com.yunji.vo.ImGroupJoinVo;
import com.yunji.vo.ImGroupMuteListVo;
import com.yunji.vo.ImGroupQueryVo;
import com.yunji.vo.ImRegVo;

import lombok.extern.slf4j.Slf4j;

/**
 * 高级群
 */
@Service
@Slf4j
public class ImAdvGroupServiceImpl extends BaseService implements IMAdvGroupService {

    @Autowired
    private NetEaseConfig netEaseConfig;

    /**
     * 创建群
     *
     * @param dto
     * @return
     */
    @Override
    public ImGroupCreateVo createAdvGroup(AdvanceGroupCreateDto dto) {

        HttpResult httpResult = null;

        String authUrl = dto.getUrl();

        try {
            httpResult = HttpUtil.getInstance().post(authUrl, "utf-8", dto.buildParams(), this.buildHeaderParams());
            if (httpResult.getOK()) {
                String content = httpResult.getContent();
                log.info("content=" + content);
                ImGroupCreateVo group = JSONObject.parseObject(content, ImGroupCreateVo.class);

                return group;
            } else {
                log.info("返回状态不对=" + httpResult.getStateCode());
                throw new BindApiException(httpResult.getStateCode(), "网易云失败");
            }


        } catch (Exception e) {

            // TODO Auto-generated catch block
            e.printStackTrace();
            throw new BindApiException(httpResult.getStateCode(), "网易云失败");
        }

    }

    @Override
    public ImGroupJoinVo joinAdvGroup(AdvanceGroupAddDto dto) {
        HttpResult httpResult = null;


        try {
            httpResult = HttpUtil.getInstance().post(dto.getUrl(), "utf-8", dto.buildParams(), this.buildHeaderParams());
            if (httpResult.getOK()) {
                String content = httpResult.getContent();
                log.info("content=" + content);

                ImGroupJoinVo joinVo = JSONObject.parseObject(content, ImGroupJoinVo.class);

                return joinVo;
            } else {
                log.info("返回状态不对=" + httpResult.getStateCode());
                throw new BindApiException(httpResult.getStateCode(), "网易云失败");
            }


        } catch (Exception e) {

            // TODO Auto-generated catch block
            e.printStackTrace();
            throw new BindApiException(httpResult.getStateCode(), "网易云失败");
        }


    }

    @Override
    public ImCommonVo removeAdvGroup(AdvanceGroupRemoveDto dto) {
        HttpResult httpResult = null;


        try {
            httpResult = HttpUtil.getInstance().post(dto.getUrl(), "utf-8", dto.buildParams(), this.buildHeaderParams());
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

            // TODO Auto-generated catch block
            e.printStackTrace();
            throw new BindApiException(httpResult.getStateCode(), "网易云失败");
        }


    }

    @Override
    public ImCommonVo kickAdvGroup(AdvanceGroupKickDto dto) {

        HttpResult httpResult = null;

        try {
            httpResult = HttpUtil.getInstance().post(dto.getUrl(), "utf-8", dto.buildParams(), this.buildHeaderParams());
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

            // TODO Auto-generated catch block
            e.printStackTrace();
            throw new BindApiException(httpResult.getStateCode(), "网易云失败");
        }


    }

    @Override
    public ImCommonVo updateAdvGroup(AdvanceGroupUpdateDto dto) {
        HttpResult httpResult = null;

        try {
            httpResult = HttpUtil.getInstance().post(dto.getUrl(), "utf-8", dto.buildParams(), this.buildHeaderParams());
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

            // TODO Auto-generated catch block
            e.printStackTrace();
            throw new BindApiException(httpResult.getStateCode(), "网易云失败");
        }

    }

    @Override
    public ImGroupQueryVo queryAdvGroup(AdvanceGroupQueryDto dto) {
        HttpResult httpResult = null;


        try {
            httpResult = HttpUtil.getInstance().post(dto.getUrl(), "utf-8", dto.buildParams(), this.buildHeaderParams());
            if (httpResult.getOK()) {
                String content = httpResult.getContent();
                log.info("content=" + content);
//					ObjectMapper om=new ObjectMapper();
                //ImGroupQueryVo queryVo=	om.readValue(content, ImGroupQueryVo.class);
                ImGroupQueryVo queryVo = JSONObject.parseObject(content, ImGroupQueryVo.class);
                return queryVo;
            } else {
                log.info("返回状态不对=" + httpResult.getStateCode());
                throw new BindApiException(httpResult.getStateCode(), "网易云失败");
            }


        } catch (Exception e) {

            // TODO Auto-generated catch block
            e.printStackTrace();
            throw new BindApiException(httpResult.getStateCode(), "网易云失败");
        }


    }

    private Map<String, String> buildHeaderParams() {
        Map<String, String> params = new HashMap<String, String>();


        String nonce = UUID.randomUUID().toString();
        String curTime = String.valueOf((new Date()).getTime() / 1000L);
        //String checkSum = NeteaseCheckSumUtil.getCheckSum("8f851752e61d", nonce ,curTime);//参考 计算CheckSum的java代码
        String checkSum = NeteaseCheckSumUtil.getCheckSum(netEaseConfig.getImAppSecret(), nonce, curTime);//参考 计算CheckSum的java代码


        // 设置请求的header
// 		params.put("AppKey", "49aae6ce1c738c1d80aab6e5c09a1a7a");
        params.put("AppKey", netEaseConfig.getImAppkey());
        params.put("Nonce", nonce);
        params.put("CurTime", curTime);
        params.put("CheckSum", checkSum);
        params.put("Content-Type", "application/x-www-form-urlencoded;charset=utf-8");
        return params;
    }


    @Override
    public ImCommonVo addAdvGroupMgr(AdvanceGroupAddMgrDto dto) {
        HttpResult httpResult = null;

        try {
            httpResult = HttpUtil.getInstance().post(dto.getUrl(), "utf-8", dto.buildParams(), this.buildHeaderParams());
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

            // TODO Auto-generated catch block
            e.printStackTrace();
            throw new BindApiException(httpResult.getStateCode(), "网易云失败");
        }

    }

    @Override
    public ImCommonVo removeAdvGroupMgr(AdvanceGroupRemoveMgrDto dto) {
        HttpResult httpResult = null;

        try {
            httpResult = HttpUtil.getInstance().post(dto.getUrl(), "utf-8", dto.buildParams(), this.buildHeaderParams());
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

            // TODO Auto-generated catch block
            e.printStackTrace();
            throw new BindApiException(httpResult.getStateCode(), "网易云失败");
        }

    }

    @Override
    public ImCommonVo handOverGroupOwner(AdvanceGroupHandOverDto dto) {
        HttpResult httpResult = null;

        try {
            httpResult = HttpUtil.getInstance().post(dto.getUrl(), "utf-8", dto.buildParams(), this.buildHeaderParams());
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

            // TODO Auto-generated catch block
            e.printStackTrace();
            throw new BindApiException(httpResult.getStateCode(), "网易云失败");
        }
    }

    @Override
    public ImGetJoinInfoVo getJoinGroup(AdvanceGroupGetJoinGroupDto dto) {
        HttpResult httpResult = null;

        try {
            httpResult = HttpUtil.getInstance().post(dto.getUrl(), "utf-8", dto.buildParams(), this.buildHeaderParams());
            if (httpResult.getOK()) {
                String content = httpResult.getContent();
                log.info("content=" + content);
                ImGetJoinInfoVo resultJoinInfo = JSONObject.parseObject(content, ImGetJoinInfoVo.class);

                return resultJoinInfo;

            } else {
                log.info("返回状态不对=" + httpResult.getStateCode());
                throw new BindApiException(httpResult.getStateCode(), "网易云失败");
            }


        } catch (Exception e) {

            // TODO Auto-generated catch block
            e.printStackTrace();
            throw new BindApiException(httpResult.getStateCode(), "网易云失败");
        }
    }

    @Override
    public ImCommonVo nickModify(AdvanceGroupNickUpdateDto dto) {
        HttpResult httpResult = null;

        try {
            httpResult = HttpUtil.getInstance().post(dto.getUrl(), "utf-8", dto.buildParams(), this.buildHeaderParams());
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

            // TODO Auto-generated catch block
            e.printStackTrace();
            throw new BindApiException(httpResult.getStateCode(), "网易云失败");
        }
    }

    @Override
    public ImCommonVo msgRemind(AdvanceGroupMsgRemindDto dto) {
        HttpResult httpResult = null;

        try {
            httpResult = HttpUtil.getInstance().post(dto.getUrl(), "utf-8", dto.buildParams(), this.buildHeaderParams());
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

            // TODO Auto-generated catch block
            e.printStackTrace();
            throw new BindApiException(httpResult.getStateCode(), "网易云失败");
        }
    }

    @Override
    public ImCommonVo muteList(AdvanceGroupMuteListDto dto) {
        HttpResult httpResult = null;

        try {
            httpResult = HttpUtil.getInstance().post(dto.getUrl(), "utf-8", dto.buildParams(), this.buildHeaderParams());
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

            // TODO Auto-generated catch block
            e.printStackTrace();
            throw new BindApiException(httpResult.getStateCode(), "网易云失败");
        }
    }

    @Override
    public ImCommonVo muteAll(AdvanceGroupMuteAllDto dto) {
        HttpResult httpResult = null;

        try {
            httpResult = HttpUtil.getInstance().post(dto.getUrl(), "utf-8", dto.buildParams(), this.buildHeaderParams());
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

            // TODO Auto-generated catch block
            e.printStackTrace();
            throw new BindApiException(httpResult.getStateCode(), "网易云失败");
        }
    }

    @Override
    public ImGroupMuteListVo getGroupMuteList(AdvanceGroupGetMuteListDto dto) {
        HttpResult httpResult = null;

        try {
            httpResult = HttpUtil.getInstance().post(dto.getUrl(), "utf-8", dto.buildParams(), this.buildHeaderParams());
            if (httpResult.getOK()) {
                String content = httpResult.getContent();
                log.info("content=" + content);
                ImGroupMuteListVo muteList = JSONObject.parseObject(content, ImGroupMuteListVo.class);

                return muteList;

            } else {
                log.info("返回状态不对=" + httpResult.getStateCode());
                throw new BindApiException(httpResult.getStateCode(), "网易云失败");
            }


        } catch (Exception e) {

            // TODO Auto-generated catch block
            e.printStackTrace();
            throw new BindApiException(httpResult.getStateCode(), "网易云失败");
        }
    }

    @Override
    public ImCommonVo leaveGroup(AdvanceGroupLeaveDto dto) {
        HttpResult httpResult = null;

        try {
            httpResult = HttpUtil.getInstance().post(dto.getUrl(), "utf-8", dto.buildParams(), this.buildHeaderParams());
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

            // TODO Auto-generated catch block
            e.printStackTrace();
            throw new BindApiException(httpResult.getStateCode(), "网易云失败");
        }
    }


    public static void main(String[] args) {
        ImAdvGroupServiceImpl group = new ImAdvGroupServiceImpl();
//		 ImUserAdvanceGroupCreateDto dto=new ImUserAdvanceGroupCreateDto();

//			dto.setTname("清华园");
//			dto.setOwner("869296030000172");
//			dto.setMembers("[\"868443020001028\",\"869296030000974\"]");
//			//869296030000974
//			dto.setAnnouncement("请大家保持文明");
//			dto.setMsg("aaaa");
//		
//			int  magree;//	int	是	管理后台建群时，0不需要被邀请人同意加入群，1需要被邀请人同意才可以加入群。其它会返回414
//			int joinmode;//	int	是	群建好后，sdk操作时，0不用验证，1需要验证,2不允许任何人加入。其它返回414
//		 ImGroupCreateVo createVo= group.createAdvGroup(dto);
//		 
//		 if(createVo.getCode()==200) {
//			 log.info("success");
//		 }

        AdvanceGroupAddDto dto = new AdvanceGroupAddDto();
//		 dto.setOwner("869296030003697");
//		 dto.setOwner("869296030000172");
//		 dto.setTid("2707484823");
//		 dto.setMembers("[\"868443020001028\"]");
//		 dto.setMsg("aaaa"); 
//		 group.joinAdvGroup(dto);

        AdvanceGroupQueryDto query = new AdvanceGroupQueryDto();
        query.setTids("[\"2707484823\"]");
        query.setOpe(1);
        group.queryAdvGroup(query);


//		 ImUserAdvanceGroupRemoveDto dto=new ImUserAdvanceGroupRemoveDto();
//		 dto.setTid("2707484823");
//		 dto.setOwner("869296030000172");
//		 group.removeAdvGroup(dto);

//		 ImUserAdvanceGroupKickDto kick=new ImUserAdvanceGroupKickDto();
//		 kick.setTid("2707484823");
//		 kick.setOwner("869296030000172");
//		 kick.setMember("868443020001028");
//		 kick.setMembers("[\"869296030000974\"]");
//		 ImCommonVo common= group.kickAdvGroup(kick);
//		 if(common.getCode()==200) {
//			 System.out.println("success");
//		 }

//		 ImuserAdvanceGroupUpdateDto update=new ImuserAdvanceGroupUpdateDto();
//		 update.setTid("2707484823");
//		 update.setOwner("869296030000172");
//		 update.setTname("福兔");
//		 update.setInvitemode(1);
//		 group.updateAdvGroup(update);


//		 ImUserAdvanceGroupAddMgrDto addMgr=new ImUserAdvanceGroupAddMgrDto();
//		 addMgr.setTid("2707484823");
//		 addMgr.setOwner("869296030000172");
//		 addMgr.setMembers("[\"869296030000172\"]");
//		 group.addAdvGroupMgr(addMgr);

        AdvanceGroupHandOverDto handOver = new AdvanceGroupHandOverDto();
//		 handOver.setLeave(2);
//		 handOver.setOwner("869296030003697");
//		 handOver.setNewowner("869296030000172");
//		 handOver.setTid("2707484823");
//		 group.handOverGroupOwner(handOver);

//		 ImUserAdvanceGroupGetJoinGroupDto getJoin=new ImUserAdvanceGroupGetJoinGroupDto();
//		 getJoin.setAccid("869296030003697");
//		 group.getJoinGroup(getJoin);

//		 ImUserAdvanceGroupNickUpdateDto nickUpdate=new ImUserAdvanceGroupNickUpdateDto();
//		 nickUpdate.setTid("2707484823");
//		 nickUpdate.setOwner("869296030000172");
//		 nickUpdate.setAccid("869296030003697");
//		 nickUpdate.setNick("futu1688");
//		 group.nickModify(nickUpdate);

//		 ImUserAdvanceGroupMsgRemindDto msgRemind=new ImUserAdvanceGroupMsgRemindDto();
//		 msgRemind.setTid("2707484823");
//		 msgRemind.setAccid("869296030003697");
//		 msgRemind.setOpe("2");
//		 group.msgRemind(msgRemind);

//		 ImUserAdvanceGroupMuteListDto mute=new ImUserAdvanceGroupMuteListDto();
//		 mute.setTid("2707484823");
//		 mute.setOwner("869296030000172");
//		 mute.setAccid("869296030003697");
//		 mute.setMute(0);
//		 group.muteList(mute);

//		 ImUserAdvanceGroupGetMuteListDto muteList=new ImUserAdvanceGroupGetMuteListDto();
//		 muteList.setTid("2707484823");
//		 muteList.setOwner("869296030000172");
//		 group.getGroupMuteList(muteList);

//		 ImuserAdvanceGroupLeaveDto leave=new ImuserAdvanceGroupLeaveDto();
//		 leave.setTid("2707484823");
//		 leave.setAccid("869296030000172");
//		 group.leaveGroup(leave);

//		 ImUserAdvanceGroupDetailDto groupDetail=new ImUserAdvanceGroupDetailDto();
//		 groupDetail.setTid(2707484823L);
//		 group.getGroupDetail(groupDetail);
    }

    @Override
    public ImGroupDetailVo getGroupDetail(AdvanceGroupDetailDto dto) {
        HttpResult httpResult = null;

        try {
            httpResult = HttpUtil.getInstance().post(dto.getUrl(), "utf-8", dto.buildParams(), this.buildHeaderParams());
            if (httpResult.getOK()) {
                String content = httpResult.getContent();
                log.info("content=" + content);

                ImGroupDetailVo groupDetail = JSONObject.parseObject(content, ImGroupDetailVo.class);

                return groupDetail;

            } else {
                log.info("返回状态不对=" + httpResult.getStateCode());
                throw new BindApiException(httpResult.getStateCode(), "网易云失败");
            }


        } catch (Exception e) {

            // TODO Auto-generated catch block
            e.printStackTrace();
            throw new BindApiException(httpResult.getStateCode(), "网易云失败");
        }

    }

//	@Override
//	public <T> T getMarkReadMsgInfo(ImUserAdvanceGroupMarkReadInfoDto dto) {
//		 HttpResult httpResult=null;
//         
//	        try {
//				httpResult = HttpUtil.getInstance().post(dto.getUrl(), "utf-8",dto.buildParams(),this.buildHeaderParams());
//				if(httpResult.getOK()){
//					String content=httpResult.getContent();
//					log.info("content="+content);
//					
//					
//				
//				}else{
//					log.info("返回状态不对="+httpResult.getStateCode());
//					throw new BindApiException(httpResult.getStateCode(),"网易云失败");
//				}
//
//			
//			} catch (Exception e) {
//				
//				// TODO Auto-generated catch block
//				e.printStackTrace();
//				throw new BindApiException(httpResult.getStateCode(),"网易云失败");
//			}
//	        
//	        return null;
//	       
//	}


}
