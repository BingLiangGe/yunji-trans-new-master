/*
 * Copyright 2013-2019 Xia Jun(3979434@qq.com).
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 *
 ***************************************************************************************
 *                                                                                     *
 *                        Website : http://www.farsunset.com                           *
 *                                                                                     *
 ***************************************************************************************
 */
package com.farsunset.lvxin.util;

public interface Constants {

	String SYSTEM = "system";

	String DEF_PASSWORD = "000000";

	long MAX_PUB_ROOT_MENU = 3;

	long MAX_PUB_SUB_MENU = 5;

	String LOCAL_BUCKET = "bucket";

	int PAGE_SIZE = 20;

	int API_PAGE_SIZE = 20;


	String REQ_PATH_HEADER = "req_source";
	String REQ_PATH_API = "api";

	interface MessageAction {

		// 用户之间的普通消息
        String ACTION_0 = "0";

		String ACTION_1 = "1";

		// 系统向用户发送的普通消息
        String ACTION_2 = "2";

		// 群里用户发送的 消息
        String ACTION_3 = "3";

		// 好友申请通知
        String ACTION_66 = "66";
        // 通过好友通知
        String ACTION_67 = "67";
        // 拒绝好友通知
        String ACTION_68 = "68";

		/*
		 * ********************************************1开头统一为聊天消息**********************************************************
		 */

		// 系统定制消息---消息被撤回
		String ACTION_101 = "101";

		// 系统定制消息---进群请求
		String ACTION_102 = "102";

		// 系统定制消息---同意进群请求
		String ACTION_103 = "103";

		// 系统定制消息---群解散消息
		String ACTION_104 = "104";

		// 系统定制消息---邀请入群请求
		String ACTION_105 = "105";

		// 系统定制消息---同意邀请入群请求
		String ACTION_106 = "106";

		// 系统定制消息---被剔除群
		String ACTION_107 = "107";

		// 系统定制消息---消息被阅读
		String ACTION_108 = "108";

		// 系统定制消息---被好友删除
		String ACTION_109 = "109";

		// 系统定制消息---好友替换了头像
		String ACTION_110 = "110";

		// 系统定制消息---好友修改了名称或者签名
		String ACTION_111 = "111";

		// 系统定制消息---用户退出了群
		String ACTION_112 = "112";

		// 系统定制消息---用户加入了群
		String ACTION_113 = "113";

		// 系统定制消息---群名称被修改
		String ACTION_114 = "114";
		
		// 系统定制消息---群公告被修改
		String ACTION_115 = "115";
		
		// 系统定制消息---群logo被修改
		String ACTION_116 = "116";
		
		/*
		 * ********************************************2开头统一为公众号消息**********************************************************
		 */
		// 系统定制消息---公众号向用户回复的消息
		String ACTION_201 = "201";

		// 系统定制消息---公众号向用户群发消息
		String ACTION_202 = "202";

		// 系统定制消息---公众号信息更新
		String ACTION_203 = "203";

		// 系统定制消息---公众号菜单信息更新
		String ACTION_204 = "204";

		// 系统定制消息---公众号LOGO更新
		String ACTION_205 = "205";

		// 系统定制消息---公众号被删除
		String ACTION_206 = "206";

		/*
		 * ********************************************2开头统一为小程序消息**********************************************************
		 */
		

		// 系统定制消息---后台设置小程序Logo
		String ACTION_300 = "300";
		
		// 系统定制消息---后台新增或者修改了小程序
		String ACTION_301 = "301";

		// 系统定制消息---后台删除了小程序
		String ACTION_302 = "302";
		/*
		 ********************************************* 4开头统一为系统控制消息**********************************************************
		 */
		// 系统定制消息---强制下线消息
		String ACTION_444 = "444";


		//系统定制消息---清除聊天记录
		String ACTION_403 = "403";

		/*
		 * ********************************************5开头统一为圈子动态消息**********************************************************
		 */
		// 系统定制消息---好友新动态消息
		String ACTION_500 = "500";

		// 系统定制消息---好友新动态评论消息
		String ACTION_501 = "501";

		// 系统定制消息---好友新动态评论回复评论消息
		String ACTION_502 = "502";

		// 系统定制消息---删除动态
		String ACTION_503 = "503";

		// 系统定制消息---删除评论或取消点赞
		String ACTION_504 = "504";

		/*
		 * ********************************************9开头统一为动作消息**********************************************************
		 */
		// 系统定制消息---好友下线消息
		String ACTION_900 = "900";

		// 系统定制消息---好友上线消息
		String ACTION_901 = "901";

		// 系统定制消息---更新组织数据
		String ACTION_997 = "997";

		// 系统定制消息---更新用户数据
		String ACTION_998 = "998";

		// 系统定制消息---在另一台设备登录强制下线消息
		String ACTION_999 = "999";

	}

	interface MessageFormat {

		// 文字
		String FORMAT_TEXT = "0";

		// 图片
		String FORMAT_IMAGE = "1";

		// 语音
		String FORMAT_VOICE = "2";

		// 文件
		String FORMAT_FILE = "3";

		// 地图
		String FORMAT_MAP = "4";
		
		// 视频
        String FORMAT_VIDEO = "8";
	}

	interface Bucket{
		String SQLITE = "sqlite";
		String CHAT_SPACE = "chat-space";
		String MOMENT_SPACE= "moment-space";
	}
}
