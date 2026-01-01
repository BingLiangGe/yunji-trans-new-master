package cn.acheng1314.trans.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

/**
 * @Title: 区域对应翻译渠道缓存修改DTO
 * @Author: X-TAN
 * @Date: 2020/5/20 10:32
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RegionChannelCacheUpdateDTO implements Serializable {

    private List<Integer> channelIds;

    private Integer regionId;

}
