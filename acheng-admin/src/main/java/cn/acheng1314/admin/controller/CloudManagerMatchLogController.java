package cn.acheng1314.admin.controller;

import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.device.dto.CloudManagerMatchLogPageDTO;
import cn.acheng1314.device.feign.RemoteCloudManagerMatchLogApi;
import cn.acheng1314.device.vo.CloudManagerMatchLogPageVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("cloud/manager/match/log")
public class CloudManagerMatchLogController {

    @Autowired
    private RemoteCloudManagerMatchLogApi remoteCloudManagerMatchLogApi;

    @PostMapping("/getPage")
    ResponseWrap<PageVo<CloudManagerMatchLogPageVO>> getPage(@RequestBody CloudManagerMatchLogPageDTO dto) {
        return remoteCloudManagerMatchLogApi.getPage(dto);
    }

}
