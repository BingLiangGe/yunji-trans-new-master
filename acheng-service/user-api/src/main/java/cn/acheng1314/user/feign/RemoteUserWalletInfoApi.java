package cn.acheng1314.user.feign;

import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.user.dto.UserWalletCoinDTO;
import cn.acheng1314.user.dto.UserWalletConsumeDTO;
import cn.acheng1314.user.vo.UserWalletInfoVO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(contextId = "remoteUserWalletInfoApi", value = "acheng-user")
public interface RemoteUserWalletInfoApi {

    @PostMapping("user/wallet/info/modifyCoin")
    ResponseWrap<Void> modifyCoin(@RequestBody UserWalletCoinDTO dto);

    @GetMapping("user/wallet/info/getWalletByUserId/{userId}")
    ResponseWrap<UserWalletInfoVO> getWalletByUserId(@PathVariable("userId") String userId);

    @PostMapping("user/wallet/info/consume")
    ResponseWrap<Void> consume(@RequestBody UserWalletConsumeDTO dto);
}
