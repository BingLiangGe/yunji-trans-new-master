package cn.acheng1314.trans.feign;

import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.trans.dto.TransVipConfigDetailDTO;
import cn.acheng1314.trans.entity.TransVipConfigDetails;
import cn.acheng1314.trans.vo.TransUserVipConfigVO;
import cn.acheng1314.trans.vo.TransVipConfigDetailsListVO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

@FeignClient(contextId = "remoteTransVipConfig", value = "acheng-trans")
public interface RemoteTransVipConfigApi {

    @PostMapping("trans/vipConfig/getDetails")
    ResponseWrap<List<TransVipConfigDetailsListVO>> getDetails(@RequestBody TransVipConfigDetailDTO dto);


    @PostMapping("trans/vipConfig/getUserDetails")
    ResponseWrap<TransUserVipConfigVO> getUserDetails(@RequestBody TransVipConfigDetailDTO dto);
}
