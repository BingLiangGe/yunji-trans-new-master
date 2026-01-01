package com.yunji.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.util.HashMap;
import java.util.Map;

/**
 * 高级群主动退群
 */
@Data
public class AdvanceGroupLeaveDto {
	String url = "https://api.netease.im/nimserver/team/leave.action";
	@NotBlank(message = "群id不能为空")
	String tid;//	String	是	网易云通信服务器产生，群唯一标识，创建群时会返回
	@NotBlank(message = "accid不能为空")
	String accid;//	String	是	退群的accid

	public Map<String, String> buildParams() {
		Map<String, String> params = new HashMap<String, String>();
		params.put("tid", tid);
		params.put("accid", accid);

		return params;
	}

}
