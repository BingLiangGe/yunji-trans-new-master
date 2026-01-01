package cn.acheng1314.device.service;

import acheng1314.cn.model.PageVo;
import cn.acheng1314.device.dto.ServeDocPageDTO;
import cn.acheng1314.device.entity.ServeDoc;
import cn.acheng1314.device.vo.ServiceDocVO;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * 文档
 *
 * @author cheng
 */
public interface IServeDocService extends IService<ServeDoc> {

    PageVo<ServiceDocVO> getPage(ServeDocPageDTO dto);
}
