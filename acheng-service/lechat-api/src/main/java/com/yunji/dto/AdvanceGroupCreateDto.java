package com.yunji.dto;

import java.util.HashMap;
import java.util.Map;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 注意：所有群操作一个ip一分钟操作次数超过6000次，会返回416错误码。
 * <p>
 * 创建群
 * 创建高级群，以邀请的方式发送给用户；
 * custom 字段是给第三方的扩展字段，第三方可以基于此字段扩展高级群的功能，构建自己需要的群；
 * 建群成功会返回tid，需要保存，以便于加人与踢人等后续操作；
 * 每个用户可创建的群数量有限制，限制值由 IM 套餐的群组配置决定，可登录管理后台查看。
 */
@Data
@ApiModel("群创建")
public class AdvanceGroupCreateDto {

    /**
     * 群创建url
     */
    String url = "https://api.netease.im/nimserver/team/create.action";
    /**
     * 创建者uid
     */
    @ApiModelProperty(required = true, value = "群创建者用户Uid", example = "63223424")
    @NotBlank(message = "用户id不能为空")
    String memberUid;
    /**
     * 群名称
     */
    @ApiModelProperty(required = true, value = "群名称", example = "云集")
    @NotBlank(message = "群名不能为空")
    String tname;

    /**
     * 群主账号
     */
    @ApiModelProperty(required = true, value = "群主用户id", example = "abc1234")
    @NotBlank(message = "群主不能为空")
    String owner;

    @ApiModelProperty(required = true, value = "成员列表不能为空", example = "['abc','dd']")
    @NotBlank(message = "成员列表不能为空")
    String members;

    @ApiModelProperty(value = "群公告", example = "大家好！")
    String announcement;
    @ApiModelProperty(value = "群描述", example = "这是一个群")
    String intro;
    @ApiModelProperty(required = true, value = "邀请发送文字", example = "欢迎入群")
    @NotBlank(message = "邀请发送的文字不能为空")
    String msg;

    /**
     * 0不需要被邀请人同意加入群，1需要被邀请人同意才可以加入群
     */
    @ApiModelProperty(required = true, value = "是否需要被邀请人同意", example = "1")
    @NotNull(message = "是否被邀请人同意不能为空")
    int magree;
    /**
     * 0不用验证，1需要验证,2不允许任何人加入
     */
    @ApiModelProperty(required = true, value = "是否允许加入", example = "1")
    @NotNull(message = "是否允许加入不能为空")
    int joinmode;
    /**
     * 否	自定义高级群扩展属性，第三方可以跟据此属性自定义扩展自己的群属性
     */
    String custom;
    /**
     * 否，群头像
     */
    String icon;
    /**
     * 被邀请人同意方式，0-需要同意(默认),1-不需要同意。
     */
    int beinvitemode = 1;
    /**
     * int	否	谁可以邀请他人入群，0-管理员(默认),1-所有人
     */
    int invitemode = 1;
    /**
     * 否	谁可以修改群资料，0-管理员(默认),1-所有人
     */
    int uptinfomode;
    /**
     * 否	谁可以更新群自定义属性，0-管理员(默认),1-所有人
     */
    int upcustommode;
    /**
     * 否	该群最大人数(包含群主)，范围：2至应用定义的最大群人数(默认:200)
     */
    int teamMemberLimit = 200;

    public Map<String, String> buildParams() {
        Map<String, String> params = new HashMap<String, String>();
        params.put("tname", tname);
        params.put("owner", owner);
        params.put("members", members);
        if (null != announcement && !"".equals(announcement)) {
            params.put("announcement", announcement);
        }
        if (null != intro && !"".equals(intro)) {
            params.put("intro", intro);
        }
        params.put("msg", msg);
        params.put("magree", Integer.toString(magree));
        params.put("joinmode", Integer.toString(joinmode));
        if (null != custom && !"".equals(custom)) {
            params.put("custom", custom);
        }
        if (null != icon && !"".equals(icon)) {
            params.put("icon", icon);
        }
        params.put("beinvitemode", Integer.toString(beinvitemode));
        params.put("invitemode", Integer.toString(invitemode));
        params.put("uptinfomode", Integer.toString(uptinfomode));
        params.put("upcustommode", Integer.toString(upcustommode));
        params.put("teamMemberLimit", Integer.toString(teamMemberLimit));
        return params;
    }

}
