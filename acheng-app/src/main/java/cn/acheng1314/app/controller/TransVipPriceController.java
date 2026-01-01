package cn.acheng1314.app.controller;

import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.trans.dto.TransVipPriceDTO;
import cn.acheng1314.trans.entity.TransVipPrice;
import cn.acheng1314.trans.feign.RemoteTransVipPriceApi;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("trans/vipPrice")
public class TransVipPriceController {

    @Autowired
    private RemoteTransVipPriceApi remoteTransVipPriceApi;

    @PostMapping("list")
    public ResponseWrap<List<TransVipPrice>> list(@RequestBody TransVipPriceDTO dto) {
        return remoteTransVipPriceApi.getVipPriceInfo(dto);
    }
}
