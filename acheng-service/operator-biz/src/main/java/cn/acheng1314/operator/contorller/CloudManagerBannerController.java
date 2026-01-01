package cn.acheng1314.operator.contorller;

import acheng1314.cn.exceptions.ValidFailedException;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.operator.dto.CloudManagerBannerAddDTO;
import cn.acheng1314.operator.dto.CloudManagerBannerQueryDTO;
import cn.acheng1314.operator.entity.CloudManagerBanner;
import cn.acheng1314.operator.service.ICloudManagerBannerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("cloud/manager/banner")
public class CloudManagerBannerController {

    @Autowired
    private ICloudManagerBannerService cloudManagerBannerService;

    @PostMapping("query")
    public ResponseWrap<List<CloudManagerBanner>> query(@RequestBody CloudManagerBannerQueryDTO dto) throws ValidFailedException {
        List<CloudManagerBanner> query = cloudManagerBannerService.query(dto);
        return ResponseWrap.<CloudManagerBanner>instance().list(query);
    }

    @PostMapping("add")
    public ResponseWrap<Void> add(@RequestBody CloudManagerBannerAddDTO dto) {
        cloudManagerBannerService.save(dto.getCloudManagerBanner());
        return ResponseWrap.<Void>instance().ok();
    }
}
