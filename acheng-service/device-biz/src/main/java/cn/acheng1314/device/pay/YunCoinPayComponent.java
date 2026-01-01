package cn.acheng1314.device.pay;

import acheng1314.cn.model.ResponseWrap;
import acheng1314.cn.util.SnowFlake;
import cn.acheng1314.device.constant.PayStatusEnum;
import cn.acheng1314.device.dto.CloudManagerMatchUserDTO;
import cn.acheng1314.device.dto.pay.MealParam;
import cn.acheng1314.device.dto.pay.PayOrderDTO;
import cn.acheng1314.device.entity.PayInfo;
import cn.acheng1314.device.enums.AppSystemCodeEnum;
import cn.acheng1314.device.service.ICloudManagerDeviceMatchService;
import cn.acheng1314.device.service.IPayInfoService;
import cn.acheng1314.operator.feign.RemotePayCoinApi;
import cn.acheng1314.user.dto.UserWalletCoinDTO;
import cn.acheng1314.user.dto.UserWalletRecordSaveDTO;
import cn.acheng1314.user.enums.UserWalletCoinTypeEnum;
import cn.acheng1314.user.feign.RemoteUserWalletInfoApi;
import cn.acheng1314.user.feign.RemoteUserWalletRecordApi;
import cn.acheng1314.user.vo.UserWalletInfoVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import javax.validation.ValidationException;
import java.math.BigDecimal;

@Component
public class YunCoinPayComponent implements BusinessPayTypeService {

    @Autowired
    private RemoteUserWalletInfoApi remoteUserWalletInfoApi;

    @Autowired
    private RemoteUserWalletRecordApi remoteUserWalletRecordApi;

    @Autowired
    private ICloudManagerDeviceMatchService cloudManagerDeviceMatchService;

    @Autowired
    private IPayInfoService payInfoService;

    @Override
    public void saveOrder(PayInfo payInfo, PayOrderDTO dto, MealParam param) {

        ResponseWrap<UserWalletInfoVO> walletResponse = remoteUserWalletInfoApi.getWalletByUserId(payInfo.getUserId());

        if (!walletResponse.getCode().equals(HttpStatus.OK.value()) || walletResponse.getData() == null) {
            throw new ValidationException(walletResponse.getMsg());
        }
        UserWalletInfoVO walletInfoVO = walletResponse.getData();

        UserWalletRecordSaveDTO recordSaveDTO = UserWalletRecordSaveDTO
                .builder()
                .id(SnowFlake.nextId() + "")
                .status(PayStatusEnum.getEnum(payInfo.getPayStatus()).name())
                .payCoin(param.getCoinNum())
                .orderNo(payInfo.getOrderNo())
                .businessType(UserWalletCoinTypeEnum.TOP_UP.name())
                .operation("+")
                .balance(walletInfoVO.getBalance())
                .userId(walletInfoVO.getUserId())
                .deviceTag(payInfo.getDeviceTag())
                .orderId(payInfo.getId())
                .build();
        remoteUserWalletRecordApi.saveRecord(recordSaveDTO);
    }

    @Override
    public void saveSuccessOrder(PayInfo payInfo) {
        payInfoService.saveOrUpdate(payInfo);

        remoteUserWalletInfoApi.modifyCoin(
                UserWalletCoinDTO.builder()
                        .userId(payInfo.getUserId())
                        .amt(new BigDecimal(payInfo.getMealDetail()))
                        .freezeBalance(BigDecimal.ZERO)
                        .type(UserWalletCoinTypeEnum.TOP_UP)
                        .orderNo(payInfo.getOrderNo())
                        .sysCode(AppSystemCodeEnum.TOP_UP.name())
                        .status(PayStatusEnum.PAY_SUCCESS.name())
                        .build());
    }
}
