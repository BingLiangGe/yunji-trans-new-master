package cn.acheng1314.trans.controller;

import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.trans.dto.TransVipConfigDetailsDTO;
import cn.acheng1314.trans.dto.TransVipConfigPageDTO;
import cn.acheng1314.trans.dto.VipConfigAddDTO;
import cn.acheng1314.trans.dto.VipConfigDetailsDTO;
import cn.acheng1314.trans.entity.TransVipConfigDetails;
import cn.acheng1314.trans.entity.TransVipPrice;
import cn.acheng1314.trans.enums.DefaultUseStatusEnum;
import cn.acheng1314.trans.service.ITransVipConfigDetailsService;
import cn.acheng1314.trans.service.ITransVipConfigService;
import cn.acheng1314.trans.service.ITransVipPriceService;
import cn.acheng1314.trans.vo.TransVipConfigDetailsVO;
import cn.acheng1314.trans.vo.VipConfigPageVO;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("trans/vip")
public class TransVipController {

    @Autowired
    private ITransVipConfigService transVipConfigService;

    @Autowired
    private ITransVipConfigDetailsService transVipConfigDetailsService;

    @Autowired
    private ITransVipPriceService transVipPriceService;

    /**
     * 会员配置分页查询
     * @param dto
     * @return
     */
    @PostMapping("page")
    public ResponseWrap<PageVo<VipConfigPageVO>> page(@RequestBody TransVipConfigPageDTO dto){
        return transVipConfigService.pageList(dto);
    }

    /**
     * 查询vip详细
     * @param id
     * @return
     */
    @GetMapping("details/{id}")
    public ResponseWrap<VipConfigDetailsDTO> details(@PathVariable("id") Integer id){
        return ResponseWrap.<VipConfigDetailsDTO>instance().ok(transVipConfigService.details(id));
    }

    /**
     * 编辑
     * @param dto
     * @return
     */
    @PostMapping("modify")
    public ResponseWrap<Void> modify(@RequestBody VipConfigDetailsDTO dto){
        transVipConfigService.modifyConfig(dto);
        return ResponseWrap.<Void>instance().ok();
    }

    /**
     * 添加
     * @param dto
     * @return
     */
    @PostMapping("addConfig")
    public ResponseWrap<Void> addConfig(@RequestBody VipConfigAddDTO dto){
        transVipConfigService.addConfig(dto);
        return ResponseWrap.<Void>instance().ok();
    }

    /**
     * 根据渠道id获取已使用设备类型
     * @param regionId
     * @return
     */
    @GetMapping("getUsedDeviceType/{regionId}")
    public ResponseWrap<List<String>> getUsedDeviceType(@PathVariable("regionId") Integer regionId){
        return ResponseWrap.<List<String>>instance().ok(transVipConfigService.getUsedDeviceType(regionId));
    }

    /**
     * 获取会员默认开通价格
     * @return
     */
    @GetMapping("getVipPriceDefaultConfig")
    public ResponseWrap<List<TransVipPrice>> getVipPriceDefaultConfig(){
        List<TransVipPrice> list = transVipPriceService.list(Wrappers.<TransVipPrice>lambdaQuery().eq(TransVipPrice::getDefaultStatus, DefaultUseStatusEnum.TRUE.getStatus()));
        return ResponseWrap.<List<TransVipPrice>>instance().ok(list);
    }

    /**
     * 获取默认会员使用次数配置信息
     * @param type
     * @return
     */
    @PostMapping("getDefaultVipConfig")
    public ResponseWrap<List<TransVipConfigDetails>> getDefaultVipConfig(@RequestBody String type){
        List<TransVipConfigDetails> list = transVipConfigDetailsService.list(Wrappers.<TransVipConfigDetails>lambdaQuery()
                .eq(TransVipConfigDetails::getType, type)
                .eq(TransVipConfigDetails::getDefaultStatus, DefaultUseStatusEnum.TRUE.getStatus()));
        return ResponseWrap.<List<TransVipConfigDetails>>instance().ok(list);
    }

    /**
     * 获取vip与普通用户会员特权
     *
     * @return
     */
    @PostMapping("getVipConfigList")
    public ResponseWrap<TransVipConfigDetailsVO> getDefaultVipConfig(@RequestBody TransVipConfigDetailsDTO dto){
        return ResponseWrap.<TransVipConfigDetailsVO>instance().ok(transVipConfigDetailsService.TransVipConfigDetails(dto));
    }

}
