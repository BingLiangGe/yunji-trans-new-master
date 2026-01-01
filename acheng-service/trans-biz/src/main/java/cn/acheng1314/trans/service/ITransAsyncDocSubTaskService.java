package cn.acheng1314.trans.service;

import cn.acheng1314.trans.entity.TransAsyncDocSubTask;
import cn.acheng1314.trans.vo.TransAsyncDocSubTaskVO;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

public interface ITransAsyncDocSubTaskService extends IService<TransAsyncDocSubTask> {


    List<TransAsyncDocSubTaskVO> getTaskList(String taskNo);

}