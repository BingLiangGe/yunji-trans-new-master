package cn.acheng1314.region.feign;

import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.region.dto.*;
import cn.acheng1314.region.entity.Region;
import cn.acheng1314.region.vo.RegionPageVO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 渠道服务
 */
@FeignClient(contextId = "remoteRegionApi", value = "acheng-region")
public interface RemoteRegionApi {

    /**
     * 根据渠道id获取渠道
     *
     * @param dto
     * @return
     */
    @PostMapping("/region/getRegion")
    @ResponseBody
    ResponseWrap<Region> getRegion(@Validated @RequestBody GetRegionDTO dto);

    /**
     * 根据渠道id集合查询渠道
     *
     * @param dto
     * @return
     */
    @PostMapping("/region/list")
    @ResponseBody
    ResponseWrap<List<Region>> list(@Validated @RequestBody RegionListDTO dto);

    /**
     * 根据渠道ID列表删除渠道
     *
     * @param dto
     * @return
     */
    @PostMapping("/region/del")
    @ResponseBody
    ResponseWrap<Boolean> delRegion(@Validated @RequestBody DelRegionDTO dto);

    /**
     * 添加渠道
     *
     * @param dto
     * @return
     */
    @PostMapping("/region/add")
    @ResponseBody
    ResponseWrap<Boolean> addRegion(@Validated @RequestBody RegionDTO dto);

    /**
     * 更新渠道
     *
     * @param dto
     * @return
     */
    @PostMapping("/region/update")
    @ResponseBody
    ResponseWrap<Boolean> updateRegion(@Validated @RequestBody RegionUpdateDTO dto);

    /**
     * 渠道信息分页获取
     *
     * @param dto
     * @return
     */
    @PostMapping("/region/page")
    @ResponseBody
    ResponseWrap<PageVo<RegionPageVO>> page(@Validated @RequestBody RegionPageDTO dto);

    /**
     * 获取所有渠道列表，不分页
     */
    @GetMapping("/region/getAllList")
    ResponseWrap<List<Region>> getAllList();

    /**
     * 根据区域id集合获取区域
     *
     * @param dto
     * @return
     */
    @PostMapping("/region/getReginByIds")
    @ResponseBody
    ResponseWrap<List<Region>> getReginByIds(@Validated @RequestBody RegionListDTO dto);

    /**
     * 根据code查询渠道
     * @param code
     * @return
     */
    @GetMapping("/region/getByRegionCode/{code}")
    ResponseWrap<Region> getByRegionCode(@PathVariable String code);
}
