package cn.acheng1314.trans.service;

import cn.acheng1314.trans.entity.TransTtWords;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.Set;

/**
 * @Title: TT翻译词典服务
 * @Author: X-TAN
 * @Date: 2020/6/12 20:26
 */
public interface ITransTtWordsService extends IService<TransTtWords> {

    void put(Set<Integer> channelIds, TransTtWords entity);


    void del(Integer id);

}
