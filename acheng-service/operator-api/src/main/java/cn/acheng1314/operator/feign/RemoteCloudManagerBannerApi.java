package cn.acheng1314.operator.feign;

import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.operator.dto.CloudManagerBannerAddDTO;
import cn.acheng1314.operator.dto.CloudManagerBannerQueryDTO;
import cn.acheng1314.operator.entity.CloudManagerBanner;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

@FeignClient(contextId = "remoteCloudManagerBannerApi", value = "acheng-operator")
public interface RemoteCloudManagerBannerApi {

    @PostMapping("cloud/manager/banner/query")
    ResponseWrap<List<CloudManagerBanner>> query(@RequestBody CloudManagerBannerQueryDTO dto);

    @PostMapping("cloud/manager/banner/add")
    ResponseWrap<Void> add(@RequestBody CloudManagerBannerAddDTO dto);
}
