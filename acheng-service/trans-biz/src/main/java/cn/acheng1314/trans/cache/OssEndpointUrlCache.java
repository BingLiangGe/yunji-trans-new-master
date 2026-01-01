package cn.acheng1314.trans.cache;

import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.pay.utils.StringUtils;
import cn.acheng1314.region.dto.GetRegionDTO;
import cn.acheng1314.region.entity.ServiceProvider;
import cn.acheng1314.region.feign.RemoteProviderApi;
import cn.acheng1314.region.vo.ServiceProviderVO;
import cn.acheng1314.trans.enums.WebSocketServerEnum;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class OssEndpointUrlCache {

    /**
     * regionId对应ossUrl
     */
    private static final ConcurrentHashMap<String, String> ossUrlMap = new ConcurrentHashMap<>();

    @Autowired
    private RemoteProviderApi remoteProviderApi;

    public String getOssUrl(String regionId) {
        String ossUrl = ossUrlMap.get(regionId);
        if (StringUtils.isBlank(ossUrl)) {
            ResponseWrap<ServiceProviderVO> providerByRegionId = remoteProviderApi.getProviderByRegionId(GetRegionDTO.builder().regionId(Integer.parseInt(regionId)).build());
            if (!Objects.equals(providerByRegionId.getCode(), HttpStatus.OK.value())) {
                return null;
            }
            ossUrl = providerByRegionId.getData().getOss();
            ossUrlMap.put(regionId, providerByRegionId.getData().getOss());
        }
        return ossUrl;
    }

    public void remove(String regionId) {
        ossUrlMap.remove(regionId);
    }
}
