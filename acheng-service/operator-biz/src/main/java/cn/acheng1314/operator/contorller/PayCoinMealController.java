package cn.acheng1314.operator.contorller;

import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.operator.dto.PayCoinMealDTO;
import cn.acheng1314.operator.dto.PayCoinMealQueryDTO;
import cn.acheng1314.operator.entity.PayCoinMeal;
import cn.acheng1314.operator.service.IPayCoinMealService;
import cn.acheng1314.operator.vo.CoinMealVO;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("pay/coin/meal")
public class PayCoinMealController {

    @Autowired
    private IPayCoinMealService payCoinMealService;

    @GetMapping("/getMeal/{userId}")
    public ResponseWrap<List<CoinMealVO>> getMeal(@PathVariable("userId") String userId) {
        return ResponseWrap.<CoinMealVO>instance().list(payCoinMealService.getList(userId));
    }

    @PostMapping("/getMealById")
    public ResponseWrap<CoinMealVO> getMealById(@RequestBody PayCoinMealQueryDTO dto) {
        return ResponseWrap.<CoinMealVO>instance().ok(payCoinMealService.getMealById(dto));
    }

    /**
     * 充值配置列表
     *
     * @param dto
     * @return
     */
    @PostMapping("/getPage")
    public ResponseWrap<PageVo<PayCoinMeal>> getPage(@RequestBody PayCoinMealDTO dto) {
        return ResponseWrap.<PayCoinMeal>instance().coverToPage(payCoinMealService.page(new Page<>(dto.getPageNum(), dto.getPageSize())));
    }

    /**
     * 保存 修改
     * @param dto
     * @return
     */
    @PostMapping("/update")
    public ResponseWrap<Void> update(@RequestBody PayCoinMealDTO dto) {
        PayCoinMeal payCoinMeal = new PayCoinMeal();
        BeanUtils.copyProperties(dto, payCoinMeal);
        payCoinMealService.saveOrUpdate(payCoinMeal);
        return ResponseWrap.<Void>instance().ok();
    }

    /**
     * 获取详情
     * @param dto
     * @return
     */
    @PostMapping("/getInfo")
    public ResponseWrap<PayCoinMeal> getInfo(@RequestBody PayCoinMeal dto) {
        payCoinMealService.getById(dto);
        return ResponseWrap.<PayCoinMeal>instance().ok(payCoinMealService.getById(dto));
    }

}
