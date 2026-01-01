package cn.acheng1314.region.service;

import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.region.dto.*;
import cn.acheng1314.region.entity.ServiceProvider;
import cn.acheng1314.region.vo.ProviderVO;
import cn.acheng1314.region.vo.ServiceProviderVO;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * 服务商信息服务
 *
 * @author yunji01
 */
public interface IServiceProviderService extends IService<ServiceProvider> {

    /**
     * 创建服务商
     *
     * @param dto
     * @return
     */
    ResponseWrap<Boolean> addServiceProvider(ServiceProviderDTO dto);


    /**
     * 修改服务商
     *
     * @param dto
     * @return
     */
    ResponseWrap<Boolean> updateServiceProvider(ServiceProviderDTO dto);


    /**
     * 通过id删除服务商（支持批量）
     *
     * @param ServiceProviderIds
     * @return
     */
    ResponseWrap<Boolean> delByIds(List<Integer> ServiceProviderIds);


    /**
     * 分页查找ServiceProvider
     *
     * @param pageDTO
     * @return
     */
    ResponseWrap<PageVo<ServiceProvider>> findPage(ServiceProviderPageDTO pageDTO);


    ResponseWrap<ServiceProviderVO> getProviderByRegionId(GetRegionDTO dto);


    ResponseWrap<ServiceProvider> getProviderById(GetServiceProviderDTO dto);

    /**
     * 根据服务商id和国家code获取服务商
     *
     * @param dto
     * @return
     */
    ResponseWrap<ProviderVO> getProviderByRegionIdAndCode(GetProviderDTO dto);

    List<ServiceProvider> findList(List<Integer> providerListIds);
}
