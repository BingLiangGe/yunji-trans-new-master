package cn.acheng1314.operator.service;

import cn.acheng1314.operator.dto.PayCoinMealDTO;
import cn.acheng1314.operator.dto.PayCoinMealQueryDTO;
import cn.acheng1314.operator.entity.PayCoinMeal;
import cn.acheng1314.operator.vo.CoinMealVO;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

public interface IPayCoinMealService extends IService<PayCoinMeal> {

    /**
     * 根据用户id获取套餐
     * @param userId
     * @return
     */
    List<CoinMealVO> getList(String userId);

    /**
     * 根据套餐id和用户id获取套餐
     * @param dto
     * @return
     */
    CoinMealVO getMealById(PayCoinMealQueryDTO dto);
}
