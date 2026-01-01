package cn.acheng1314.trans.mapper;

import cn.acheng1314.trans.entity.TransAsyncTask;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Select;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 异步转写任务表
 */
@Repository
public interface TransAsyncTaskMapper extends BaseMapper<TransAsyncTask> {

    /**
     * 查询不为失败，或不为成功的转写任务
     *
     * @return
     */
    @Select("SELECT * FROM t_trans_async_task WHERE status != -1 and status != 4")
    List<TransAsyncTask> queryResultList();

}