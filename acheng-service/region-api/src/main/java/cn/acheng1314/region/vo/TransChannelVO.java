package cn.acheng1314.region.vo;

import lombok.Data;

/**
 * @Title:
 * @Author: X-TAN
 * @Date: 2020/5/20 10:32
 */
@Data
public class TransChannelVO {

    private Integer channelId;

    private String channelCode;

    private String channelName;

    public static TransChannelVO builder(Integer channelId, String channelCode, String channelName) {
        TransChannelVO vo = new TransChannelVO();
        vo.setChannelId(channelId);
        vo.setChannelCode(channelCode);
        vo.setChannelName(channelName);
        return vo;
    }
}
