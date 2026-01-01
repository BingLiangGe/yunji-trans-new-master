package cn.acheng1314.trans.controller;

import acheng1314.cn.exceptions.ValidFailedException;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.device.dto.GetDeviceByTagDTO;
import cn.acheng1314.device.entity.Device;
import cn.acheng1314.device.feign.RemoteDeviceApi;
import cn.acheng1314.trans.config.DefaultRegion;
import cn.acheng1314.trans.dto.TransVipPriceDTO;
import cn.acheng1314.trans.entity.TransVipPrice;
import cn.acheng1314.trans.service.ITransVipPriceService;
import cn.acheng1314.trans.vo.TransVipPriceVO;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("trans/vip/price")
public class TransVipPriceController {

    @Autowired
    private ITransVipPriceService transVipPriceService;

    @Autowired
    private RemoteDeviceApi remoteDeviceApi;

    @Autowired
    private DefaultRegion defaultRegion;

    /**
     * 根据订单id获取VIP支付详细
     * @param princeId
     * @return
     */
    @GetMapping("/getVipPrince/{princeId}")
    public ResponseWrap<TransVipPriceVO> getVipPrince(@PathVariable("princeId") Integer princeId){
        TransVipPrice transVipPrice = transVipPriceService.getById(princeId);
        TransVipPriceVO transVipPriceVO = new TransVipPriceVO();
        BeanUtils.copyProperties(transVipPrice, transVipPriceVO);
        return ResponseWrap.<TransVipPriceVO>instance().ok(transVipPriceVO);
    }

    /**
     * 根据设备获取vip套餐列表
     * @return
     */
    @PostMapping("/getVipPriceInfo")
    public ResponseWrap<List<TransVipPrice>> getVipPriceInfo(@RequestBody TransVipPriceDTO dto){
        ResponseWrap<Device> deviceByTag = remoteDeviceApi.getDeviceByTag(GetDeviceByTagDTO.builder().deviceTag(dto.getDeviceTag()).build());
        Integer regionId = defaultRegion.getRegionId();
        if(null != deviceByTag.getData()){
            regionId = deviceByTag.getData().getRegionId();
        }
        return ResponseWrap.<List<TransVipPrice>>instance().ok(transVipPriceService.list(Wrappers.<TransVipPrice>lambdaQuery()
                .eq(TransVipPrice::getRegionId, regionId)));
    }
}
