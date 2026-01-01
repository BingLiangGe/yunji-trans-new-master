package cn.acheng1314.multimedia.feign;

import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.multimedia.dto.OssFileDTO;
import cn.acheng1314.multimedia.dto.OssFileSTSDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.Map;

@FeignClient(contextId = "remoteOssFileApi", value = "acheng-multimedia")
public interface RemoteOssFileApi {

    @PostMapping("/oss/file/getUploadUrl")
    ResponseWrap<Map<String, String>> uploadUrl(@RequestBody OssFileDTO dto);

    @PostMapping("/oss/file/getSTS")
    ResponseWrap<OssFileSTSDTO> getSTS(@RequestBody OssFileDTO dto);
}
