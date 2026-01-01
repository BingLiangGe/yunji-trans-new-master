package com.yunji.dto;


import java.text.DateFormat;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import javax.validation.constraints.NotBlank;


import lombok.Data;

@Data
public class ImUserDto implements java.io.Serializable {
    String url = "https://api.netease.im/nimserver/user/create.action";
    @NotBlank(message = "用户id不能为空")
    private String memberUid;
    @NotBlank(message = "用户账号不能为空")
    private String accid;
    private String name;
    private String props;
    private String icon;
    private String token;
    private String sign;
    private String email;
    private String birth;
    private String mobile;
    private String gender;
    private String ex;

//	@JsonFormat(pattern = "yyyy-MM-dd")
//	public Date getBirth() {
//		return birth;
//	}
//
//	public void setBirth(Date birth) {
//		this.birth = birth;
//	}

//	public Map<String, String> buildParams() {
//	  	  Map<String, String> params = new HashMap<String, String>();
//	  	  params.put("accid", accid);
//	  	  if(null!=name&&!"".equals(name)) {
//	  		  params.put("name", name);
//	  	  }
//	  	  if(null!=props&&!"".equals(props)) {
//	  		  params.put("props", props);
//	  	  }
//	  	  if(null!=icon&&!"".equals(icon)) {
//	  		  params.put("icon", icon);
//	  	  }
//	  	  if(null!=token&&!"".equals(token)) {
//	  		  params.put("token", token);
//	  	  }
//	  	  if(null!=sign&&!"".equals(sign)) {
//	  		  params.put("sign", sign);
//	  	  }
//	  	  if(null!=email&&!"".equals(email)) {
//	  		  params.put("email", email);
//	  	  }
//	  	  if(null!=birth) {
//	  		  Date b=this.getBirth();
//	  		  DateFormat df=new SimpleDateFormat("yyyy-MM-dd");
//	  		  params.put("birth", df.format(b));
//	  	  }
//	  	  if(null!=mobile&&!"".equals(mobile)) {
//	  		  params.put("mobile", mobile);
//	  	  }
////	  	 if(null!=gender) {
////	  		 params.put("gender", Integer.toString(gender));
////	  	 }
//	  	  
//	  	 if(null!=ex&&!"".equals(ex)) {
//	  		  params.put("ex", ex);
//	  	  }
//	      return params;
//	  }

}
