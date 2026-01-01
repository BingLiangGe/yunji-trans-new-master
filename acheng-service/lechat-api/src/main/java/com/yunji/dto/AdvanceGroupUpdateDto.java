package com.yunji.dto;

import java.util.HashMap;
import java.util.Map;

import javax.validation.constraints.NotBlank;

import lombok.Data;

/**
 * 编辑群资料
 * 高级群基本信息修改
 */
@Data
public class AdvanceGroupUpdateDto {
    String url = "https://api.netease.im/nimserver/team/update.action";
    @NotBlank(message = "群id")
    String tid;//	String	是	网易云通信服务器产生，群唯一标识，创建群时会返回
    @NotBlank(message = "群名不能为空")
    String tname;//	String	否	群名称，最大长度64字符
    @NotBlank(message = "群主账号不能为空")
    String owner;//	String	是	群主用户帐号，最大长度32字符
    String announcement;//	String	否	群公告，最大长度1024字符
    String intro;//	String	否	群描述，最大长度512字符
    int joinmode;//	int	否	群建好后，sdk操作时，0不用验证，1需要验证,2不允许任何人加入。其它返回414
    String custom;//	String	否	自定义高级群扩展属性，第三方可以跟据此属性自定义扩展自己的群属性。（建议为json）,最大长度1024字符
    String icon;//	String	否	群头像，最大长度1024字符
    int beinvitemode = 1;//	int	否	被邀请人同意方式，0-需要同意(默认),1-不需要同意。其它返回414
    int invitemode = 1;//	int	否	谁可以邀请他人入群，0-管理员(默认),1-所有人。其它返回414
    int uptinfomode;//int	否	谁可以修改群资料，0-管理员(默认),1-所有人。其它返回414
    int upcustommode;//	int	否	谁可以更新群自定义属性，0-管理员(默认),1-所有人。其它返回414
    int teamMemberLimit = 200;//	int	否	该群最大人数(包含群主)，范围：2至应用定义的最大群人数(默认:200)。其它返回414

    public Map<String, String> buildParams() {
        Map<String, String> params = new HashMap<String, String>();
        params.put("tid", tid);
        if (null != tname && !"".equals(tname)) {
            params.put("tname", tname);
        }
        params.put("owner", owner);
        if (null != announcement && !"".equals(announcement)) {
            params.put("announcement", announcement);
        }
        if (null != intro && !"".equals(intro)) {
            params.put("intro", intro);
        }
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
