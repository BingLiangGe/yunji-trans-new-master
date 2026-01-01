package cn.acheng1314.device.factory;

import cn.acheng1314.device.dto.AppShareDTO;
import cn.acheng1314.device.vo.DeviceCloudFile2VO;
import org.dom4j.DocumentException;

public interface DeviceCloudFileFactoryService {

    DeviceCloudFile2VO getFileIds(AppShareDTO dto) throws DocumentException;

    String download(AppShareDTO dto) throws DocumentException;

}
