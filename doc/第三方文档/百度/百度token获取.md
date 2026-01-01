# 百度token获取
**请求参数**
```
https://openapi.baidu.com/oauth/2.0/token
grant_type = client_credentials
client_id = Va5yQRHl********LT0vuXV4
client_secret = 0rDSjzQ20XUj5i********PQSzr5pVw2
```

| 参数 | 类型     | 描述    |
| ------------ | :------------: | ------------- |
|grant_type|String|默认为：`client_credentials`|
|client_id|String|接入百度应用的-`appKey`|
|client_secret|String|接入百度应用的-`appSecret`|

**返回参数**
```json
{
    "access_token": "1.a6b7dbd428f731035f771b8d********.86400.1292922000-2346678-124328",
    "expires_in": 2592000,
    "refresh_token": "2.385d55f8615fdfd9edb7c4b********.604800.1293440400-2346678-124328",
    "scope": "public audio_tts_post ...",
    "session_key": "ANXxSNjwQDugf8615Onqeik********CdlLxn",
    "session_secret": "248APxvxjCZ0VEC********aK4oZExMB",
}
```
**注：**
- 使用GET或者POST均可进行访问
- scope中含有**audio_tts_post** 表示有语音合成能力，没有该audio_tts_post 的token调用接口会返回502错误。
- 返回的 access_token 就是token。过期时间是expires_in（秒）
