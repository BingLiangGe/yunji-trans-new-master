package cn.acheng1314.operator.feign;

import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.operator.dto.PayCoinMealQueryDTO;
import cn.acheng1314.operator.entity.PayCoinMeal;
import cn.acheng1314.operator.vo.CoinMealVO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

@FeignClient(contextId = "remotePayCoinApi", value = "acheng-operator")
public interface RemotePayCoinApi {

    @GetMapping("pay/coin/meal/getMeal/{userId}")
    ResponseWrap<List<CoinMealVO>> getMeal(@PathVariable("userId") String userId);

    @PostMapping("pay/coin/meal/getMealById")
    ResponseWrap<CoinMealVO> getMealById(@RequestBody PayCoinMealQueryDTO dto);
}
