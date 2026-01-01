package cn.acheng1314.trans.cache;

import acheng1314.cn.model.PageVo;
import acheng1314.cn.util.RedisKeyFormatUtil;
import cn.acheng1314.device.entity.ActiveDevice;
import cn.acheng1314.device.feign.RemoteActiveDeviceApi;
import cn.acheng1314.trans.cache.listener.base.ListenPrefix;
import cn.acheng1314.trans.entity.TransBlacklist;
import cn.acheng1314.trans.service.ITransBlacklistService;
import cn.acheng1314.trans.vo.TagBlackListVO;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Component
public class BlackListCache {

    public final static String serviceName = "ws_lock";

    public final static String serviceTagName = "ws:lock:tag";

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;


    /**
     * 获取查询
     *
     * @param pageNum
     * @param pageSize
     * @return
     */
    public IPage<TagBlackListVO> tagBlackList(Integer pageNum, Integer pageSize) {
        //初始化返回对象
        Page<TagBlackListVO> page = new Page<>(pageNum, pageSize);
        //分页查询
        if (pageNum == 0) pageNum = 1;
        long endPointSpot = pageNum * pageSize;
        long startPointSpot = endPointSpot - pageSize;
        //查询分页结果集
        Set<Object> range = redisTemplate.opsForZSet().range(RedisKeyFormatUtil.tagBlackListKey, startPointSpot, endPointSpot);
        //不存在分页结果集返回空结果
        if (CollectionUtils.isEmpty(range)) return page;
        //转换结果集对象
        List<TagBlackListVO> collect = range.stream().map(item -> (TagBlackListVO) item).collect(Collectors.toList());
        //查询总数据条目
        Long size = redisTemplate.opsForZSet().size(RedisKeyFormatUtil.tagBlackListKey);
        //封装返回结果对象
        page.setTotal(null == size ? 0 : size);
        page.setRecords(collect);
        return page;
    }

    @Async
    public void tagBlackListRecord(String deviceTag, Long requestNum) {
        TagBlackListVO tagBlackListVO = new TagBlackListVO();
        tagBlackListVO.setDeviceTag(deviceTag);
        tagBlackListVO.setRequestNum(requestNum);
        redisTemplate.opsForZSet().add(RedisKeyFormatUtil.tagBlackListKey, tagBlackListVO, requestNum);
    }


    /**
     * 设备黑名单失效监听
     *
     * @param key
     */
    @ListenPrefix(serviceTagName + ":blacklist:")
    public void blackTagExpired(String key) {
        redisTemplate.opsForZSet().remove(RedisKeyFormatUtil.tagBlackListKey, key.substring(key.lastIndexOf(":") + 1));
    }

    /**
     * ip黑名单失效监听
     *
     * @param key
     */
    @ListenPrefix(serviceName + ":blacklist:")
    public void blackIpExpired(String key) {
        redisTemplate.opsForZSet().remove(RedisKeyFormatUtil.ipBlackListKey, key.substring(key.lastIndexOf(":") + 1));
    }
}
