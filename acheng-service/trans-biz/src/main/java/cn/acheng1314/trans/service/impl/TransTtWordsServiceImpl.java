package cn.acheng1314.trans.service.impl;

import cn.acheng1314.trans.entity.TransTtWords;
import cn.acheng1314.trans.mapper.TransTtWordsMapper;
import cn.acheng1314.trans.service.ITransTtChannelWordsService;
import cn.acheng1314.trans.service.ITransTtWordsService;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Set;

/**
 * @Title:
 * @Author: X-TAN
 * @Date: 2020/6/12 20:26
 */
@Slf4j
@Service
public class TransTtWordsServiceImpl extends ServiceImpl<TransTtWordsMapper, TransTtWords> implements ITransTtWordsService {

    @Autowired
    private ITransTtChannelWordsService transTtChannelWordsService;

    @Override
    public void put(Set<Integer> channelIds, TransTtWords entity) {
        //优先根据id进行查询，如果没有传入id，则根据文本词典内容查询，如果有则不进行任何修改。
        TransTtWords transTtWords;
        if (null != entity.getId()) {
            transTtWords = baseMapper.selectById(entity.getId());
        } else {
            transTtWords = baseMapper.selectOne(Wrappers.<TransTtWords>lambdaQuery()
                    .eq(TransTtWords::getFromText, entity.getFromText())
                    .eq(TransTtWords::getToText, entity.getToText()));
        }
        //如果不存在该术语，则添加术语入库，如果已经存在术语，则将id赋值给entity，进行后续操作
        if (null == transTtWords) {
            log.info("术语不存在,添加术语：{}", JSON.toJSONString(entity));
            baseMapper.insert(entity);
        } else {
            log.info("术语存在，设置术语id为：{}", entity.getId());
            entity.setId(transTtWords.getId());
        }

        //添加通道术语
        channelIds.forEach(item -> transTtChannelWordsService.addOrUpdate(item, entity));
    }

    @Override
    public void del(Integer id) {
        transTtChannelWordsService.del(id);
        removeById(id);
    }
}
