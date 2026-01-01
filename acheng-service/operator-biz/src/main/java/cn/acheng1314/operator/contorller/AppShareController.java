package cn.acheng1314.operator.contorller;

import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.device.dto.AppShareDTO;
import cn.acheng1314.device.vo.DeviceCloudFileVO;
import cn.acheng1314.operator.entity.AppShare;
import cn.acheng1314.operator.service.IAppShareService;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 分享controller
 */

@RestController
@RequestMapping("/app/share")
public class AppShareController {

    @Autowired
    private IAppShareService appShareService;


    /**
     * 生成分享链接
     */
    @ApiOperation(value = "生成分享链接")
    @PostMapping("/createShare")
    public ResponseWrap<AppShare> createShare(@RequestBody AppShareDTO dto) {
        return ResponseWrap.<AppShare>instance().ok(appShareService.createShare(dto));
    }

    /**
     * 获取数据
     * @param shareId
     * @return
     */
    @GetMapping("/getDate/{shareId}")
    public ResponseWrap<List<DeviceCloudFileVO>> getDate(@PathVariable("shareId") String shareId){
        return ResponseWrap.<List<DeviceCloudFileVO>>instance().ok(appShareService.getFile(shareId));
    }

//    public ResponseWrap<AppShareVO> createShare(){
//
//    }
//
//    public ResponseWrap<AppShare> getById(){
//
//    }
}
