package com.yunji.utils;

import java.lang.reflect.Field;

import java.util.HashSet;
import java.util.Set;


/**
 * 缓存 key 声明
 */
public class CacheKeys {

    private static final String GLOBEL_KEY = "yunji_";

    private static final String MEMBER_KEY = "member_";


    private static CacheKey build(String key, int exprie) {
        return new CacheKey(GLOBEL_KEY + key, exprie);
    }

    private static CacheKey buildMember(String key, int exprie) {
        return new CacheKey(MEMBER_KEY + key, exprie);
    }

    /**
     * 参与商品索引竞选，防止多实例同时构建索引
     */
    public static final CacheKey KEY_USERMODEL = build("usermodel", CacheKey.MINUTES30);

    /**
     * --------------------------------------------会员相关--------------------------------------------------------
     **/

    public static final CacheKey SSO_MEMBER_TOKEN_ = buildMember("sso_member_token_", CacheKey.DAY30);


    //首页菜单静态key
    public static final CacheKey KEY_WEB_INDEX = build("xj_web_index_", CacheKey.MINUTES10);

    public static final CacheKey KEY_WEB_IMAGE_RAND_ = build("xj_web_image_rand_", CacheKey.MINUTES3);

    //验证码
    public static final CacheKey KEY_WEB_FORGET_RAND_ = build("xj_web_forget_rand_", CacheKey.MINUTES5);

    //消息队列日志
    public static final CacheKey KEY_MESSAGE_QUEUE_LOG_ = build("xj_message_queue_log_", CacheKey.MAX);

    //短信发送日志
    public static final CacheKey KEY_SMS_QUEUE_LOG_ = build("xj_sms_queue_log_", CacheKey.MAX);

    //短信验证码基数
    public static final CacheKey KEY_SEND_SMS_COUNT = build("web_send_sms_count", CacheKey.DAY1);

    //推荐位置
    public static final CacheKey KEY_RECOMMEND_POSITION_NO = build("recommend_position_no_", CacheKey.DAY1);

    //推荐位置内容
    public static final CacheKey KEY_RECOMMEND_CONTENT_ID = build("recommend_content_id_", CacheKey.DAY1);


    /**
     * --------------------------------------------会员相关--------------------------------------------------------
     **/
    //会员
    public static final CacheKey KEY_MEMBER_ID = buildMember("id_", CacheKey.MINUTES10);
    public static final CacheKey KEY_MANAGERS_ID = buildMember("managers_id_", CacheKey.MINUTES10);

    public static final CacheKey KEY_USERTAGS_ID = buildMember("usetags_id_", CacheKey.MINUTES10);
    public static final CacheKey KEY_TAGS_ID = buildMember("tags_id_", CacheKey.MINUTES10);

    /**--------------------------------------------店铺相关--------------------------------------------------------**/
    //店铺

    /**--------------------------------------------产品相关--------------------------------------------------------**/
    //产品

    //采购


    /**
     * 检查cachekeys是否存在重复定义
     */
    static {
        Field[] fields = CacheKeys.class.getDeclaredFields();
        Set<String> reSet = new HashSet<String>();
        Set<String> tmpSet = new HashSet<String>();
        for (Field field : fields) {
            try {
                field.setAccessible(true);
                Object object = field.get(CacheKeys.class);
                if (object instanceof CacheKey) {
                    CacheKey ck = (CacheKey) object;
                    for (String string : tmpSet) {
                        if (string.startsWith(ck.getKey()) || ck.getKey().startsWith(string)) {
                            reSet.add(ck.getKey());
                            reSet.add(string);
                        }
                    }
                    tmpSet.add(ck.getKey());
                }
            } catch (IllegalArgumentException e1) {
                e1.printStackTrace();
            } catch (IllegalAccessException e1) {
                e1.printStackTrace();
            }
        }
        if (!reSet.isEmpty()) {
            System.err.println("CacheKeys 出现混淆定义,请核查:" + reSet);
        }
    }

}
