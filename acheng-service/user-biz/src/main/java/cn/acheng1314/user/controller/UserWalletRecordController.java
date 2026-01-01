package cn.acheng1314.user.controller;

import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.device.constant.PayStatusEnum;
import cn.acheng1314.user.dto.UserWalletRecordDTO;
import cn.acheng1314.user.dto.UserWalletRecordSaveDTO;
import cn.acheng1314.user.entity.UserWalletRecord;
import cn.acheng1314.user.service.IUserWalletRecordService;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.sql.Wrapper;
import java.util.List;


@RestController
@RequestMapping("user/wallet/record")
public class UserWalletRecordController {

    @Autowired
    private IUserWalletRecordService userWalletRecordService;

    @PostMapping("saveRecord")
    public ResponseWrap<Void> saveRecord(@RequestBody UserWalletRecordSaveDTO dto) {
        userWalletRecordService.saveRecord(dto);
        return ResponseWrap.<Void>instance().ok();
    }

    /**
     * 获取云币账户明细
     *
     * @param dto
     * @return
     */
    @PostMapping("getList")
    public ResponseWrap<PageVo<UserWalletRecord>> getList(@RequestBody UserWalletRecordDTO dto) {
        return ResponseWrap.<UserWalletRecord>instance().coverToPage(userWalletRecordService.page(new Page<>(dto.getPageNum(), dto.getPageSize()), Wrappers.<UserWalletRecord>lambdaQuery()
                .eq(null != dto.getUserId(), UserWalletRecord::getUserId, dto.getUserId())
                .eq(StringUtils.isNotEmpty(dto.getBusinessType()), UserWalletRecord::getBusinessType, dto.getBusinessType())
                .apply(StringUtils.isNotEmpty(dto.getStartDate()), "date_format (create_time,'%Y-%m-%d') >= date_format('{0}','%Y-%m-%d')", dto.getStartDate())
                .apply(StringUtils.isNotEmpty(dto.getEndDate()), "date_format (create_time,'%Y-%m-%d') <= date_format('{0}','%Y-%m-%d')", dto.getEndDate())
                .eq(UserWalletRecord::getStatus, PayStatusEnum.PAY_SUCCESS)
                .orderByDesc(UserWalletRecord::getCreateTime)
        ));
    }

    @GetMapping("/getRecord/{orderId}")
    public ResponseWrap<UserWalletRecord> getRecord(@PathVariable("orderId") String orderId) {
        if (StringUtils.isEmpty(orderId)) {
            return ResponseWrap.<UserWalletRecord>instance().initHttpCode(HttpStatus.BAD_REQUEST, "订单号不为空");
        }
        return ResponseWrap.<UserWalletRecord>instance().ok(userWalletRecordService.getOne(Wrappers.<UserWalletRecord>lambdaQuery().eq(UserWalletRecord::getOrderId, orderId)));
    }
}
