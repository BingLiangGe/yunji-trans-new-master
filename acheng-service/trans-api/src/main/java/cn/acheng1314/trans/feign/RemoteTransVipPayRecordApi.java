package cn.acheng1314.trans.feign;

import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.trans.dto.TransVipPayRecordAddDTO;
import cn.acheng1314.trans.entity.TransVipPayRecord;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(contextId = "remoteTransVipPayRecordApi", value = "acheng-trans")
public interface RemoteTransVipPayRecordApi {

    @PostMapping("trans/vip/pay/record/save")
    ResponseWrap<Void> save(@RequestBody TransVipPayRecordAddDTO dto);

    @GetMapping("trans/vip/pay/record/getByOrderId/{orderId}")
    ResponseWrap<TransVipPayRecord> getByOrderId(@PathVariable("orderId") String orderId);
}
