package cn.acheng1314.trans.feign;

import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.trans.dto.DelTransRegionDTO;
import cn.acheng1314.trans.dto.TransRegionDTO;
import cn.acheng1314.trans.dto.TransRegionPageDTO;
import cn.acheng1314.trans.dto.UpdateTransRegionDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseBody;

/**
 * 语言区域服务
 */
@FeignClient(contextId = "remoteTransRegionService", value = "acheng-trans")
public interface RemoteTransRegionApi {
    /**
     * 区域添加
     *
     * @param dto
     * @return
     */
    @PostMapping("/lang/region/add")
    @ResponseBody
    ResponseWrap add(@Validated @RequestBody TransRegionDTO dto);

    /**
     * 区域删除
     *
     * @param dto
     * @return
     */
    @PostMapping("/lang/region/del")
    @ResponseBody
    ResponseWrap del(@Validated @RequestBody DelTransRegionDTO dto);

    /**
     * 区域修改
     *
     * @param dto
     * @return
     */
    @PostMapping("/lang/region/update")
    @ResponseBody
    ResponseWrap update(@Validated @RequestBody UpdateTransRegionDTO dto);

    /**
     * 查询
     *
     * @param dto
     * @return
     */
    @PostMapping("/lang/region/page")
    @ResponseBody
    ResponseWrap listByPage(@Validated @RequestBody TransRegionPageDTO dto);
}
