package com.yunji.dto;

import lombok.Data;

/**
 * 用户登录登出事件记录查询
 * <p>
 * 跟据时间段查询用户的登录登出记录，每次最多返回100条。
 * 2.不提供分页支持，第三方需要跟据时间段来查询。
 * 3.此接口需要联系客户经理开通方能生效，生效后可以查询。不支持查询开通前的登录登出事件记录。
 */
@Data
public class HistoryUserEventsDto {

    String url = "https://api.netease.im/nimserver/history/queryUserEvents.action";

    String accid;//	String	是	要查询用户的accid
    String begintime;//	String	是	开始时间，ms
    String endtime;//	String	是	截止时间，ms
    String limit;//	int	是	本次查询的消息条数上限(最多100条),小于等于0，或者大于100，会提示参数错误
    String reverse;//	int	否	1按时间正序排列，2按时间降序排列。其它返回参数414错误。默认是按降序排列
}
