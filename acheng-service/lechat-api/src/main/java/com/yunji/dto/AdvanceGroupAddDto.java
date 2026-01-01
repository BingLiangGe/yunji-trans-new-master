package com.yunji.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.bouncycastle.asn1.cmc.TaggedRequest;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.HashMap;
import java.util.Map;

/**
 * 拉人入群
 * 可以批量邀请，邀请时需指定群主；
 * 2.当群成员达到上限时，再邀请某人入群返回失败；
 * 3.当群成员达到上限时，被邀请人“接受邀请"的操作也将返回失败
 */
@Data
public class AdvanceGroupAddDto {

    String url = "https://api.netease.im/nimserver/team/add.action";
    @ApiModelProperty(required = false, value = "组uid", example = "66663221124")
    String groupUid;
    /**
     * 是	网易云通信服务器产生，群唯一标识，创建群时会返回
     */
    @ApiModelProperty(required = true, value = "群ID", example = "1ab32111")
    @NotBlank(message = "tid不能为空")
    String tid;
    /**
     * 是	群主用户帐号，最大长度32字符
     */
    @ApiModelProperty(required = true, value = "群主账号", example = "abca122432")
    @NotBlank(message = "群主账号不能为空")
    String owner;
    /**
     * 是	["aaa","bbb"](JSONArray对应的accid
     */
    @ApiModelProperty(required = true, value = "加入群的成员", example = "['abc','abc']")
    @NotBlank(message = "加入群的成员不能为空")
    String members;
    /**
     * 是	管理后台建群时，0不需要被邀请人同意加入群，1需要被邀请人同意才可以加入群
     */
    @ApiModelProperty(required = true, value = "是否需要被邀请人同意")
    @NotNull(message = "是否同意不为空")
    int magree;
    /**
     * 是	邀请发送的文字
     */
    @ApiModelProperty(required = true, value = "发送邀请文字", example = "欢迎加入")
    @NotBlank(message = "发送邀请文字不能为空")
    String msg;
    /**
     * 否	自定义扩展字段
     */
    String attach;

    public Map<String, String> buildParams() {
        Map<String, String> params = new HashMap<String, String>();
        params.put("tid", tid);
        params.put("owner", owner);
        params.put("members", members);
        params.put("magree", Integer.toString(magree));
        params.put("msg", msg);
        if (null != attach && !"".equals(attach)) {
            params.put("attach", attach);
        }
        return params;
    }
}
