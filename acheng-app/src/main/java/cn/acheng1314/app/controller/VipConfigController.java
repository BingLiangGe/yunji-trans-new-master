package cn.acheng1314.app.controller;

import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.trans.dto.TransVipConfigDetailDTO;
import cn.acheng1314.trans.feign.RemoteTransVipConfigApi;
import cn.acheng1314.trans.vo.TransUserVipConfigVO;
import cn.acheng1314.trans.vo.TransVipConfigDetailsListVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("vip/config")
public class VipConfigController {

    @Autowired
    private RemoteTransVipConfigApi remoteTransVipConfigApi;

    @PostMapping("/getDetails")
    ResponseWrap<List<TransVipConfigDetailsListVO>> getDetails(@RequestBody TransVipConfigDetailDTO dto){
      return remoteTransVipConfigApi.getDetails(dto);
    }


    @PostMapping("/getUserDetails")
    ResponseWrap<TransUserVipConfigVO> getUserDetails(@RequestBody TransVipConfigDetailDTO dto){
        return remoteTransVipConfigApi.getUserDetails(dto);
    }
}
