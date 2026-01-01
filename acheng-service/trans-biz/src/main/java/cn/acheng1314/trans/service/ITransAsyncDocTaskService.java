package cn.acheng1314.trans.service;

import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.aliyun.enums.OSSYunJiSpeechFolderEnum;
import cn.acheng1314.device.entity.Device;
import cn.acheng1314.trans.dto.CreateAsyncDocTaskDTO;
import cn.acheng1314.trans.dto.CreateAsyncDocTaskPageDTO;
import cn.acheng1314.trans.entity.TransAsyncDocTask;
import com.baomidou.mybatisplus.extension.service.IService;

public interface ITransAsyncDocTaskService extends IService<TransAsyncDocTask> {

    TransAsyncDocTask createTask(CreateAsyncDocTaskDTO dto, Integer regionId);

    void transferAndUpload(String oss, OSSYunJiSpeechFolderEnum folder, CreateAsyncDocTaskDTO dto, Device device, TransAsyncDocTask task);

    ResponseWrap<PageVo<TransAsyncDocTask>> pageList(CreateAsyncDocTaskPageDTO pageDTO);
}
