package cn.acheng1314.app.vo;

import cn.acheng1314.device.entity.CloudManagerComponent;
import cn.acheng1314.device.vo.CloudManagerComponentVO;
import lombok.Data;

import java.util.List;

@Data
public class CloudManagerHomeVO {

    private List<CloudManagerComponentVO> deviceFunction;

    private List<CloudManagerComponentVO> deviceServer;
}
