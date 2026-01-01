package cn.acheng1314.trans.service;

import cn.acheng1314.trans.dto.VideoAsyncTransCreateDTO;
import cn.acheng1314.trans.dto.VideoAsyncTransQueryDTO;
import cn.acheng1314.trans.dto.VideoAsyncTransCreateSubDTO;
import cn.acheng1314.trans.vo.VideoAsyncTransVO;

public interface IVideoAsyncTransService {

    String createTask(VideoAsyncTransCreateDTO dto);

    void startTask(VideoAsyncTransCreateDTO dto, String orderNo);

    VideoAsyncTransVO queryTask(VideoAsyncTransQueryDTO dto);

    void createSubTask(VideoAsyncTransCreateSubDTO dto);

    void startSubTask(VideoAsyncTransCreateSubDTO dto);


}
