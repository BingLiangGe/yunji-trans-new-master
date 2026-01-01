package cn.acheng1314.device.pay;

import cn.acheng1314.device.dto.pay.MealParam;
import cn.acheng1314.device.dto.pay.PayOrderDTO;
import cn.acheng1314.device.entity.PayInfo;

public interface BusinessPayTypeService {

    void saveOrder(PayInfo payInfo, PayOrderDTO dto, MealParam param);

    void saveSuccessOrder(PayInfo payInfo);
}
