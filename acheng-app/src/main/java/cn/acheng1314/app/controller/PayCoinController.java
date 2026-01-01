package cn.acheng1314.app.controller;

import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.app.security.core.pojo.UserPrincipal;
import cn.acheng1314.operator.feign.RemotePayCoinApi;
import cn.acheng1314.operator.vo.CoinMealVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("pay/coin")
public class PayCoinController {

    @Autowired
    private RemotePayCoinApi remotePayCoinApi;

    @GetMapping("getCoinMeal")
    public ResponseWrap<List<CoinMealVO>> getCoinMeal(@AuthenticationPrincipal UserPrincipal userPrincipal){
        return remotePayCoinApi.getMeal(userPrincipal.getUserId());
    }

}
