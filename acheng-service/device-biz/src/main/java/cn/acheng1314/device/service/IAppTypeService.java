package cn.acheng1314.device.service;

import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.device.dto.AddAppTypeDTO;
import cn.acheng1314.device.dto.DelAppTypeDTO;
import cn.acheng1314.device.dto.PageAppTypeDTO;
import cn.acheng1314.device.dto.UpdateAppTypeDTO;
import cn.acheng1314.device.entity.AppType;
import cn.acheng1314.device.vo.AppTypeVO;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * app类型操作service
 *
 * @author cheng
 */
public interface IAppTypeService extends IService<AppType> {
    /**
     * 添加app类型
     *
     * @param dto
     * @return
     */
    ResponseWrap<Boolean> add(AddAppTypeDTO dto);

    ResponseWrap<Boolean> updateAppType(UpdateAppTypeDTO dto);

    ResponseWrap<PageVo<AppTypeVO>> getPage(PageAppTypeDTO dto);

    ResponseWrap<Boolean> delById(DelAppTypeDTO dto);

    List<AppType> getByDeviceType(Integer deviceTypeId);
}
