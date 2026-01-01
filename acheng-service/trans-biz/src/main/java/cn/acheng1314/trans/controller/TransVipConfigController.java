package cn.acheng1314.trans.controller;

import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.trans.dto.TransVipConfigDTO;
import cn.acheng1314.trans.dto.TransVipConfigDetailDTO;
import cn.acheng1314.trans.dto.TransVipConfigPageDTO;
import cn.acheng1314.trans.entity.TransVipConfig;
import cn.acheng1314.trans.service.ITransVipConfigService;
import cn.acheng1314.trans.vo.TransUserVipConfigVO;
import cn.acheng1314.trans.vo.TransVipConfigDetailsListVO;
import com.baomidou.mybatisplus.core.metadata.IPage;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("trans/vipConfig/")
public class TransVipConfigController {

    @Autowired
    private ITransVipConfigService transVipConfigService;

    /**
     * 获取增值服务配置列表
     * @param dto
     * @return
     */
    @PostMapping("getVipConfig")
    public ResponseWrap<IPage<TransVipConfig>> getVipConfig(@RequestBody TransVipConfigPageDTO dto) {
        return ResponseWrap.<IPage<TransVipConfig>>instance().ok(transVipConfigService.getPage(dto));
    }

    @PostMapping("update")
    public ResponseWrap<Void> getVipConfig(@RequestBody TransVipConfigDTO dto) {
        transVipConfigService.saveOrUpdateDto(dto);
        return ResponseWrap.<Void>instance().ok();
    }

    /**
     * 普通会员权益配置信息
     * @param dto
     * @return
     */
    @PostMapping("/getDetails")
    public ResponseWrap<List<TransVipConfigDetailsListVO>> getDetails(@RequestBody TransVipConfigDetailDTO dto){
        return ResponseWrap.<List<TransVipConfigDetailsListVO>>instance().ok(transVipConfigService.getVipConfigDetails(dto.getDeviceTag()));
    }

    /**
     * 获取不同等级用户配置信息
     * @param dto
     * @return
     */
    @PostMapping("/getUserDetails")
    public ResponseWrap<TransUserVipConfigVO> getUserConfig(@RequestBody TransVipConfigDetailDTO dto){
        return ResponseWrap.<TransUserVipConfigVO>instance().ok(transVipConfigService.getUserVipConfig(dto.getDeviceTag()));
    }

}
