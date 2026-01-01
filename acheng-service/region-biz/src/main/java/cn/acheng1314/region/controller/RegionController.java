package cn.acheng1314.region.controller;

import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.region.dto.*;
import cn.acheng1314.region.entity.Region;
import cn.acheng1314.region.service.IRegionService;
import cn.acheng1314.region.vo.RegionPageVO;
import cn.acheng1314.region.vo.RegionVO;
import cn.acheng1314.region.vo.TransChannelVO;
import cn.acheng1314.trans.feign.RemoteTranslationBasicsApi;
import cn.acheng1314.trans.vo.TransChannelsVO;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.util.CollectionUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/region")
@Api("渠道信息控制器")
public class RegionController {

    @Autowired
    private IRegionService regionService;

    @Autowired
    private RemoteTranslationBasicsApi remoteTranslationBasicsApi;

    @PostMapping("/getRegion")
    @ApiOperation(value = "根据渠道id获取渠道")
    public ResponseWrap<Region> getRegion(@Validated @RequestBody GetRegionDTO dto) {
        return ResponseWrap.<Region>instance().wrap(regionService.getById(dto.getRegionId()), "获取渠道信息成功");
    }

    @ApiOperation(value = "根据渠道ID列表删除对应渠道")
    @PostMapping("/del")
    public ResponseWrap<Boolean> delRegion(@Validated @RequestBody DelRegionDTO dto) {
        if (CollectionUtils.isEmpty(dto.getRegionIds())) {
            return ResponseWrap.<Boolean>instance().initHttpCode(HttpStatus.BAD_REQUEST, "删除渠道信息失败，未选中渠道信息！");
        }
        return regionService.delByIds(dto.getRegionIds());
    }

    @ApiOperation(value = "创建渠道信息")
    @PostMapping("/add")
    public ResponseWrap<Boolean> addRegion(@Validated @RequestBody RegionDTO dto) {
        if (null != dto.getId()) {
            return ResponseWrap.<Boolean>instance().initHttpCode(HttpStatus.BAD_REQUEST, "创建渠道失败，创建时渠道id不应存在！");
        }
        return regionService.addRegion(dto);
    }

    @ApiOperation(value = "更新渠道信息")
    @PostMapping("/update")
    public ResponseWrap<Boolean> updateRegion(@Validated @RequestBody RegionUpdateDTO dto) {
        if (null == dto.getId()) {
            return ResponseWrap.<Boolean>instance().initHttpCode(HttpStatus.BAD_REQUEST, "修改渠道失败，修改渠道时id应存在！");
        }
        regionService.updateRegion(dto);
        return ResponseWrap.<Boolean>instance().ok();
    }

    @ApiOperation("查询渠道的分页信息")
    @PostMapping("/page")
    public ResponseWrap<PageVo<RegionPageVO>> page(@Validated @RequestBody RegionPageDTO dto) {
        //分页查询区域信息
        IPage<RegionVO> page = regionService.findPage(dto);

        //查询当前系统可用翻译通道
        List<TransChannelsVO> transChannelsVOList = remoteTranslationBasicsApi.channels().getData();

        //填充区域绑定的翻译通道信息
        IPage<RegionPageVO> result = page.convert(regionVO -> {
            RegionPageVO pageVO = new RegionPageVO();
            pageVO.setId(regionVO.getId());
            pageVO.setIsCompany(regionVO.getIsCompany());
            pageVO.setRegionName(regionVO.getRegionName());
            pageVO.setRemark(regionVO.getRemark());
            pageVO.setServiceProviderName(regionVO.getServiceProviderName());

            //如果区域未配置任何翻译通道支持直接返回空数组
            JSONArray jsonArray = JSONArray.parseArray(regionVO.getChannels());
            if (CollectionUtils.isEmpty(jsonArray)) {
                pageVO.setChannels(new ArrayList<>());
                return pageVO;
            }

            //区域绑定的渠道id列表
            List<Integer> channelIds = jsonArray.stream().map(item -> Integer.parseInt(item.toString())).collect(Collectors.toList());

            //id转换成信息实体
            List<TransChannelVO> list = transChannelsVOList.stream()
                    .filter(item -> channelIds.contains(item.getChannelId()))
                    .map(item -> TransChannelVO.builder(item.getChannelId(), item.getChannelCode(), item.getChannelName()))
                    .collect(Collectors.toList());

            //填充
            pageVO.setChannels(list);
            return pageVO;
        });
        return ResponseWrap.<RegionPageVO>instance().coverToPage(result, "查询成功");
    }

    @ApiOperation(value = "根据渠道id获取渠道列表，不分页")
    @PostMapping("/list")
    public ResponseWrap<List<Region>> list(@Validated @RequestBody RegionListDTO dto) {
        return regionService.findList(dto);
    }

    @ApiOperation(value = "根据服务商id查询渠道，分页")
    @PostMapping("/getRegionByServiceProvider")
    public ResponseWrap<PageVo<Region>> getRegionByServiceProviderId(@Validated @RequestBody GetRegionByServiceProviderPageDTO dto) {
        return regionService.getRegionPageByServiceProviderId(dto);
    }

    @ApiOperation(value = "获取所有渠道列表，不分页")
    @GetMapping("/getAllList")
    public ResponseWrap<List<Region>> getAllList() {
        return ResponseWrap.<List<Region>>instance().wrap(regionService.list(), "获取所有渠道列表成功！");
    }

    @ApiOperation("根据区域id集合获取区域")
    @PostMapping("/getReginByIds")
    public ResponseWrap<List<Region>> getReginByIds(@Validated @RequestBody RegionListDTO dto) {
        if (CollectionUtils.isEmpty(dto.getIds())) {
            return ResponseWrap.<List<Region>>instance().initHttpCode(HttpStatus.BAD_REQUEST, "设备编号不能为空！");
        }
        return regionService.getReginByIds(dto);
    }

    /**
     * 根据code查询渠道
     * @param code
     * @return
     */
    @GetMapping("getByRegionCode/{code}")
    public ResponseWrap<Region> getByRegionCode(@PathVariable String code){
        return ResponseWrap.<Region>instance().ok(regionService.getOne(Wrappers.<Region>lambdaQuery().eq(Region::getCode, code)));

    }
}
