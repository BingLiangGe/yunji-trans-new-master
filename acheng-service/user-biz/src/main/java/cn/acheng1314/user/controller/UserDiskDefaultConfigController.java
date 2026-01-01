package cn.acheng1314.user.controller;

import acheng1314.cn.exceptions.BusinessException;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.user.dto.UserDiskConfigAddDTO;
import cn.acheng1314.user.entity.UserDiskDefaultConfig;
import cn.acheng1314.user.service.IUserDiskDefaultConfigService;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/user/disk/default/config")
public class UserDiskDefaultConfigController {

    @Autowired
    private IUserDiskDefaultConfigService userDiskDefaultConfigService;

    /**
     * 渠道网盘默认大小设置
     * @param dto
     * @return
     */
    @PostMapping("/add")
    public ResponseWrap<Void> add(@RequestBody @Validated UserDiskConfigAddDTO dto) {
        UserDiskDefaultConfig config = userDiskDefaultConfigService.getOne(Wrappers.<UserDiskDefaultConfig>lambdaQuery().eq(UserDiskDefaultConfig::getRegionId, dto.getRegionId()));
        if (null != config){
            throw new BusinessException("该渠道已配置");
        }
        config = new UserDiskDefaultConfig();
        config.setDefaultSize(dto.getSize());
        config.setRegionId(dto.getRegionId());
        userDiskDefaultConfigService.save(config);
        return ResponseWrap.<Void>instance().ok();
    }

}
