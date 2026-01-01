package cn.acheng1314.region.service;

import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.region.dto.*;
import cn.acheng1314.region.entity.Region;
import cn.acheng1314.region.vo.RegionVO;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * 渠道信息服务
 *
 * @author cheng
 */
public interface IRegionService extends IService<Region> {

    /**
     * 通过id删除渠道（支持批量）
     *
     * @param regionIds
     * @return
     */
    ResponseWrap<Boolean> delByIds(List<Integer> regionIds);

    /**
     * 创建渠道
     *
     * @param dto
     * @return
     */
    ResponseWrap<Boolean> addRegion(RegionDTO dto);

    /**
     * 修改渠道
     *
     * @param dto
     * @return
     */
    ResponseWrap<Boolean> updateRegion(RegionUpdateDTO dto);

    /**
     * 分页查找region
     *
     * @param dto
     * @return
     */
    IPage<RegionVO> findPage(RegionPageDTO dto);


    ResponseWrap<List<Region>> findList(RegionListDTO dto);


    /**
     * 根据服务商id查找渠道
     *
     * @param getRegionByServiceProviderDTO
     * @return
     */
    List<Region> getRegionByServiceProviderId(GetRegionByServiceProviderDTO getRegionByServiceProviderDTO);


    /**
     * 根据服务商id查找渠道，分页
     *
     * @param dto
     * @return
     */
    ResponseWrap<PageVo<Region>> getRegionPageByServiceProviderId(GetRegionByServiceProviderPageDTO dto);

    ResponseWrap<List<Region>> getReginByIds(RegionListDTO dto);
}
