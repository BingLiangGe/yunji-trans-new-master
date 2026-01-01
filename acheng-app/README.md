
#### SpringSecurity相关
- 获取当前请求者用户信息,在接口方法上添加参数UserPrincipal,并加以@AuthenticationPrincipal注解,用户信息会自动装配
- 需要特殊处理的url,先在SecurityConstants中进行定义,然后在YunjiAuthorizeConfigProvider类中统一配置