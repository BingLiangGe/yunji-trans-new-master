package cn.acheng1314.trans.feign;

import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.trans.dto.TransVipPriceDTO;
import cn.acheng1314.trans.entity.TransVipPrice;
import cn.acheng1314.trans.vo.TransVipPriceVO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

@FeignClient(contextId = "remoteTransVipPriceApi", value = "acheng-trans")
public interface RemoteTransVipPriceApi {

    @GetMapping("trans/vip/price/getVipPrince/{princeId}")
    ResponseWrap<TransVipPriceVO> getVipPrince(@PathVariable("princeId") Integer princeId);

    @PostMapping("trans/vip/price/getVipPriceInfo")
    ResponseWrap<List<TransVipPrice>> getVipPriceInfo(@RequestBody TransVipPriceDTO dto);
}
