package cn.acheng1314.trans.service;

import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.trans.dto.TransVipConfigDTO;
import cn.acheng1314.trans.dto.TransVipConfigPageDTO;
import cn.acheng1314.trans.dto.VipConfigAddDTO;
import cn.acheng1314.trans.dto.VipConfigDetailsDTO;
import cn.acheng1314.trans.entity.TransVipConfig;
import cn.acheng1314.trans.entity.TransVipConfigDetails;
import cn.acheng1314.trans.enums.TransVipConfigTypeEnum;
import cn.acheng1314.trans.vo.TransUserVipConfigVO;
import cn.acheng1314.trans.vo.TransVipConfigDetailsListVO;
import cn.acheng1314.trans.vo.VipConfigPageVO;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

public interface ITransVipConfigService extends IService<TransVipConfig> {

    ResponseWrap<PageVo<VipConfigPageVO>> pageList(TransVipConfigPageDTO dto);

    void modifyConfig(VipConfigDetailsDTO dto);

    VipConfigDetailsDTO details(Integer id);

    void addConfig(VipConfigAddDTO dto);

    /**
     * 根据渠道获取已有配置的设备类型
     * @param regionId
     * @return
     */
    List<String> getUsedDeviceType(Integer regionId);

    /**
     * 获取设备使用次数
     * @param deviceTag
     * @return
     */
    int getDeviceTransTimes(String deviceTag, String systemCode, TransVipConfigTypeEnum typeEnum);

    TransVipConfigDetails getVipConfigDetail(String deviceTag, String systemCode);


    IPage<TransVipConfig> getPage(TransVipConfigPageDTO dto);

    void saveOrUpdateDto(TransVipConfigDTO dto);

    List<TransVipConfigDetailsListVO> getVipConfigDetails(String deviceTag);

    TransUserVipConfigVO getUserVipConfig(String deviceTag);
}
