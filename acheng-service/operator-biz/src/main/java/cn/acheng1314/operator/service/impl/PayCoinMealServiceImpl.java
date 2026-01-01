package cn.acheng1314.operator.service.impl;

import acheng1314.cn.exceptions.ValidFailedException;
import cn.acheng1314.device.constant.PayStatusEnum;
import cn.acheng1314.device.entity.PayInfo;
import cn.acheng1314.device.feign.RemotePayInfoApi;
import cn.acheng1314.operator.dto.PayCoinMealQueryDTO;
import cn.acheng1314.operator.entity.PayCoinMeal;
import cn.acheng1314.operator.mapper.PayCoinMealMapper;
import cn.acheng1314.operator.service.IPayCoinMealService;
import cn.acheng1314.operator.vo.CoinMealVO;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service("payCoinMealService")
public class PayCoinMealServiceImpl extends ServiceImpl<PayCoinMealMapper, PayCoinMeal> implements IPayCoinMealService {

    @Autowired
    private RemotePayInfoApi remotePayInfoApi;

    @Override
    public List<CoinMealVO> getList(String userId) {

        List<PayInfo> payInfos = remotePayInfoApi.getPayInfoByUser(userId).getData();

        List<PayCoinMeal> list = this.list();

        if (CollectionUtils.isEmpty(list)) {
            throw new ValidFailedException("请联系管理员配置充值套餐");
        }

        LocalDateTime now = LocalDateTime.now();

        //没有消费记录直接返回套餐
        if (CollectionUtils.isEmpty(payInfos)) {
            return list.stream().map(item -> {
                CoinMealVO coinMealVO = new CoinMealVO();
                //未在活动期间内，无优惠
                if (item.getStartTime().isBefore(now) || item.getEndTime().isAfter(now)) {
                    coinMealVO.setId(item.getId());
                    coinMealVO.setOriginalPrice(item.getOriginalPrice());
                    coinMealVO.setCoinNum(item.getCoinNum());
                    coinMealVO.setHasDiscount(Boolean.FALSE);
                    return coinMealVO;
                }
                BeanUtils.copyProperties(item, coinMealVO);
                return coinMealVO;
            }).collect(Collectors.toList());
        }
        Map<Integer, Long> timesMap = payInfos.stream()
                .filter(item -> item.getPayStatus().equals(PayStatusEnum.PAY_SUCCESS.getCode()))
                .collect(Collectors.groupingBy(PayInfo::getMealId, Collectors.counting()));

        Map<Integer, PayCoinMeal> mealMap = list.stream().collect(Collectors.toMap(PayCoinMeal::getId, meal -> meal));

        return mealMap.keySet().stream().map(payCoinMeal -> {
            CoinMealVO coinMealVO = new CoinMealVO();
            PayCoinMeal coinMeal = mealMap.get(payCoinMeal);
            Long times = timesMap.get(payCoinMeal);
            //消费记录大于限定次数，原价返回
            if (times == null || coinMeal.getTimes() > times) {
                BeanUtils.copyProperties(coinMeal, coinMealVO);
                coinMealVO.setHasDiscount(Boolean.TRUE);
            } else {
                coinMealVO.setId(coinMeal.getId());
                coinMealVO.setOriginalPrice(coinMeal.getOriginalPrice());
                coinMealVO.setCoinNum(coinMeal.getCoinNum());
                coinMealVO.setHasDiscount(Boolean.FALSE);
            }
            return coinMealVO;
        }).collect(Collectors.toList());
    }

    @Override
    public CoinMealVO getMealById(PayCoinMealQueryDTO dto) {
        PayCoinMeal coinMeal = this.getOne(Wrappers.<PayCoinMeal>lambdaQuery().eq(PayCoinMeal::getId, dto.getMealId()));

        CoinMealVO coinMealVO = new CoinMealVO();

        LocalDateTime now = LocalDateTime.now();

        //未在活动期间内，原价购买
        if (coinMeal.getStartTime().isBefore(now) || coinMeal.getEndTime().isAfter(now)) {
            coinMealVO.setHasDiscount(Boolean.FALSE);
            coinMealVO.setCoinNum(coinMeal.getCoinNum());
            coinMealVO.setOriginalPrice(coinMeal.getOriginalPrice());
            coinMealVO.setId(coinMeal.getId());
            return coinMealVO;
        }

        //无消费订单订单，优惠价格购买
        List<PayInfo> payInfos = remotePayInfoApi.getPayInfoByUser(dto.getUserId()).getData();
        if (CollectionUtils.isEmpty(payInfos)) {
            BeanUtils.copyProperties(coinMeal, coinMealVO);
            coinMealVO.setHasDiscount(Boolean.TRUE);
            return coinMealVO;
        }

        //未超过优惠次数，优惠价格购买
        List<Integer> times = payInfos.stream()
                .filter(item -> item.getPayStatus().equals(PayStatusEnum.PAY_SUCCESS.getCode()))
                .filter(item -> item.getMealId().equals(coinMeal.getId()))
                .map(PayInfo::getMealId).collect(Collectors.toList());
        if (CollectionUtils.isEmpty(times) || times.size() < coinMeal.getTimes()) {
            BeanUtils.copyProperties(coinMeal, coinMealVO);
            coinMealVO.setHasDiscount(Boolean.TRUE);
            return coinMealVO;
        }
        coinMealVO.setId(coinMeal.getId());
        coinMealVO.setHasDiscount(Boolean.FALSE);
        coinMealVO.setCoinNum(coinMeal.getCoinNum());
        coinMealVO.setOriginalPrice(coinMeal.getOriginalPrice());
        return coinMealVO;
    }
}
