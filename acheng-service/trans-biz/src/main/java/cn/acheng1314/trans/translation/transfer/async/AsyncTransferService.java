package cn.acheng1314.trans.translation.transfer.async;

import cn.acheng1314.trans.translation.common.model.async.AsyncTransferChannelRequestModel;
import cn.acheng1314.trans.translation.common.model.async.CreateAsyncTaskResponseModel;
import cn.acheng1314.trans.translation.common.model.async.QueryAsyncTaskResponseModel;
import cn.acheng1314.trans.translation.common.model.ChannelRequestParamsModel;

/**
 * @Title: 异步转写统一服务接口类
 * @Author: X-TAN
 * @Date: 2020/6/5 16:49
 */
public interface AsyncTransferService {

    /**
     * 创建任务
     *
     * @param params 通道必要参数
     * @return 返回通道方的taskId，任务编号 非空
     */
    CreateAsyncTaskResponseModel createTask(AsyncTransferChannelRequestModel request, ChannelRequestParamsModel params);

    /**
     * 查询任务状态,如果状态是已经转写完成，则返回转换的文本结果
     *
     * @param params 通道必要参数
     * @return 系统统一状态枚举
     */
    QueryAsyncTaskResponseModel queryStatusAndGetResult(AsyncTransferChannelRequestModel request, ChannelRequestParamsModel params);
}
