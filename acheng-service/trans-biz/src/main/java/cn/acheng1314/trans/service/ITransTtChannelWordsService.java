package cn.acheng1314.trans.service;

import cn.acheng1314.trans.entity.TransTtChannelWords;
import cn.acheng1314.trans.entity.TransTtWords;
import com.baomidou.mybatisplus.extension.service.IService;
import org.springframework.scheduling.annotation.Async;

/**
 * @Title: TT翻译词典服务
 * @Author: X-TAN
 * @Date: 2020/6/12 20:26
 */
public interface ITransTtChannelWordsService extends IService<TransTtChannelWords> {

    void addOrUpdate(Integer channelId, TransTtWords ttWords);

    @Async
    void del(Integer wordId);
}
