package cn.acheng1314.device.service;

import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.device.dto.*;
import cn.acheng1314.device.entity.AppLog;
import cn.acheng1314.device.vo.AppLogVO;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

public interface IAppLogService extends IService<AppLog> {
    /**
     * 获取app更新信息
     *
     * @param dto
     * @return
     */
    ResponseWrap<List<AppLogVO>> getAppUpdate(GetAppUpdateDTO dto);

    /**
     * 添加app更新，app类型必须存在，渠道必须存在，app版本必须比当前的高，设备类型必须存在
     *
     * @param dto
     */
    ResponseWrap<Boolean> addUpdate(AddAppUpdateDTO dto);

    ResponseWrap<Boolean> updateAppLog(UpdateAppUpdateDTO dto);

    ResponseWrap<Boolean> delAppLog(DelAppUpdateDTO dto);

    ResponseWrap<PageVo<AppLogVO>> getAppUpdatePage(PageAppUpdateDTO dto);
}
