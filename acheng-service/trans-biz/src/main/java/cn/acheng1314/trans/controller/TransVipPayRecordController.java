package cn.acheng1314.trans.controller;

import acheng1314.cn.model.ResponseWrap;
import acheng1314.cn.util.SnowFlake;
import cn.acheng1314.trans.dto.TransVipPayRecordAddDTO;
import cn.acheng1314.trans.entity.TransVipPayRecord;
import cn.acheng1314.trans.service.ITransVipPayRecordService;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * VIP支付记录
 */
@RequestMapping("trans/vip/pay/record")
@RestController
public class TransVipPayRecordController {

    @Autowired
    private ITransVipPayRecordService transVipPayRecordService;

    /**
     * 保存vip支付记录
     * @param dto
     * @return
     */
    @PostMapping("save")
    public ResponseWrap<Void> save(@RequestBody TransVipPayRecordAddDTO dto){
        TransVipPayRecord transVipPayRecord = new TransVipPayRecord();
        BeanUtils.copyProperties(dto, transVipPayRecord);
        transVipPayRecord.setId(SnowFlake.nextId()+"");
        transVipPayRecordService.save(transVipPayRecord);
        return ResponseWrap.<Void>instance().ok();
    }

    /**
     * 根据订单id获取VIP支付详细
     * @param orderId
     * @return
     */
    @GetMapping("getByOrderId/{orderId}")
    public ResponseWrap<TransVipPayRecord> getByOrderId(@PathVariable("orderId") String orderId){
        TransVipPayRecord vipPayRecord = transVipPayRecordService.getOne(Wrappers.<TransVipPayRecord>lambdaQuery().eq(TransVipPayRecord::getPayOrderId, orderId));
        return ResponseWrap.<TransVipPayRecord>instance().ok(vipPayRecord);
    }
}
