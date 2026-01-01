package cn.acheng1314.operator.service;

import acheng1314.cn.exceptions.ValidFailedException;
import cn.acheng1314.operator.dto.CloudManagerBannerQueryDTO;
import cn.acheng1314.operator.entity.CloudManagerBanner;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

public interface ICloudManagerBannerService extends IService<CloudManagerBanner> {

    List<CloudManagerBanner> query(CloudManagerBannerQueryDTO queryDTO) throws ValidFailedException;
}
