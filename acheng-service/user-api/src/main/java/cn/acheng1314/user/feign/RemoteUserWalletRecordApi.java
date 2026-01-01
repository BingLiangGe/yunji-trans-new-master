package cn.acheng1314.user.feign;

import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.user.dto.UserWalletRecordDTO;
import cn.acheng1314.user.dto.UserWalletRecordSaveDTO;
import cn.acheng1314.user.entity.UserWalletRecord;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

@FeignClient(contextId = "remoteUserWalletRecordApi", value = "acheng-user")
public interface RemoteUserWalletRecordApi {

    @PostMapping("user/wallet/record/saveRecord")
    ResponseWrap<Void> saveRecord(@RequestBody UserWalletRecordSaveDTO dto);

    @GetMapping("user/wallet/record/getRecord/{orderNo}")
    ResponseWrap<UserWalletRecord> getRecord(@PathVariable("orderNo") String orderNo);

    @PostMapping("user/wallet/record/getList")
    ResponseWrap<PageVo<UserWalletRecord>> getList(@RequestBody UserWalletRecordDTO dto);
}
