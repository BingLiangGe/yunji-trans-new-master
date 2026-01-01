package cn.acheng1314.device.controller;

import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.device.dto.AddAppTypeDTO;
import cn.acheng1314.device.dto.DelAppTypeDTO;
import cn.acheng1314.device.dto.PageAppTypeDTO;
import cn.acheng1314.device.dto.UpdateAppTypeDTO;
import cn.acheng1314.device.service.IAppTypeService;
import cn.acheng1314.device.vo.AppTypeVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * app类型处理器
 *
 * @author cheng
 */
@RestController
@RequestMapping("/appType")
public class AppTypeController {

    @Autowired
    private IAppTypeService appTypeService;

    @PostMapping("/add")
    public ResponseWrap<Boolean> add(@Validated @RequestBody AddAppTypeDTO dto) {
        return appTypeService.add(dto);
    }

    @PostMapping("/update")
    public ResponseWrap<Boolean> update(@Validated @RequestBody UpdateAppTypeDTO dto) {
        return appTypeService.updateAppType(dto);
    }

    @PostMapping("/page")
    public ResponseWrap<PageVo<AppTypeVO>> page(@Validated @RequestBody PageAppTypeDTO dto) {
        return appTypeService.getPage(dto);
    }

    @PostMapping("/del")
    public ResponseWrap<Boolean> del(@Validated @RequestBody DelAppTypeDTO dto){
        return appTypeService.delById(dto);
    }
}
