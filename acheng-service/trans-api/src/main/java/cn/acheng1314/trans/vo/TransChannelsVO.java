package cn.acheng1314.trans.vo;

import cn.acheng1314.trans.entity.TransChannel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Title:
 * @Author: X-TAN
 * @Date: 2020/5/20 10:32
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TransChannelsVO {

    private Integer channelId;

    private String channelCode;

    private String channelName;

    /**
     * 封装返回服务源结果
     *
     * @param transChannel
     * @return
     */
    public static TransChannelsVO convert(TransChannel transChannel) {
        return TransChannelsVO.builder()
                .channelId(transChannel.getId())
                .channelCode(transChannel.getChannelCode())
                .channelName(transChannel.getChannelName())
                .build();
    }

}
