package cn.acheng1314.trans.controller;

import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.trans.dto.VideoAsyncTransCreateDTO;
import cn.acheng1314.trans.dto.VideoAsyncTransCreateSubDTO;
import cn.acheng1314.trans.dto.VideoAsyncTransQueryDTO;
import cn.acheng1314.trans.service.IVideoAsyncTransService;
import cn.acheng1314.trans.vo.VideoAsyncTransVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 会议视频录音转写
 */
@RestController
@RequestMapping("video/async/trans")
public class VideoAsyncTransController {

    @Autowired
    private IVideoAsyncTransService videoAsyncTransService;

    @PostMapping("createTask")
    public ResponseWrap<String> createTask(@RequestBody VideoAsyncTransCreateDTO dto){
        String taskNo = videoAsyncTransService.createTask(dto);
        videoAsyncTransService.startTask(dto, taskNo);
        return ResponseWrap.<String>instance().ok(taskNo);
    }

    @PostMapping("queryTask")
    public ResponseWrap<VideoAsyncTransVO> queryTask(@RequestBody VideoAsyncTransQueryDTO dto){
        return ResponseWrap.<VideoAsyncTransVO>instance().ok(videoAsyncTransService.queryTask(dto));
    }

    @PostMapping("createSubTask")
    public ResponseWrap<Void> createSubTask(@RequestBody VideoAsyncTransCreateSubDTO dto){

        videoAsyncTransService.createSubTask(dto);

        videoAsyncTransService.startSubTask(dto);

        return ResponseWrap.<Void>instance().ok();
    }
}
