/*
 * Copyright 2013-2019 Xia Jun(3979434@qq.com).
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 *
 ***************************************************************************************
 *                                                                                     *
 *                        Website : http://www.farsunset.com                           *
 *                                                                                     *
 ***************************************************************************************
 */
package com.farsunset.lvxin.service.impl;

import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.region.dto.GetRegionDTO;
import cn.acheng1314.region.dto.RegionPageDTO;
import cn.acheng1314.region.entity.Region;
import cn.acheng1314.region.feign.RemoteRegionApi;
import cn.acheng1314.region.vo.RegionPageVO;
import com.farsunset.lvxin.model.Organization;
import com.farsunset.lvxin.service.OrganizationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class OrganizationServiceImpl implements OrganizationService {

//    @Resource
//    private OrganizationRepository organizationRepository;

//    @Resource
//    private SQLiteDatabaseService<Organization, String> sqLiteDatabaseService;

    @Autowired
    private RemoteRegionApi regionApi;

//    @Override
//    public void add(Organization model) {
//        organizationRepository.save(model);
//        sqLiteDatabaseService.add(model);
//    }

    @Override
    public Organization queryByCode(Integer code) {
        ResponseWrap<Region> regionWrap = regionApi.getRegion(new GetRegionDTO(code));
        if (null != regionWrap && HttpStatus.OK.value() == regionWrap.getCode()) {
            return Organization.parseRegion(regionWrap.getData());
        }
        return null;
    }

    @Override
    public boolean isExist(Integer code) {
        return null != queryByCode(code);
    }


//    @Override
//    public void delete(String code) {
//        organizationRepository.deleteById(code);
//        sqLiteDatabaseService.delete(code);
//    }

    @Override
    public List<Organization> queryList() {
        ResponseWrap<List<Region>> regionAllList = regionApi.getAllList();
        if (null != regionAllList && HttpStatus.OK.value() == regionAllList.getCode()) {
            return regionAllList.getData().stream().map(Organization::parseRegion).collect(Collectors.toList());
        }
        return null;
    }

    @Override
    public Page<Organization> queryPage(Pageable pageable) {
        RegionPageDTO dto = new RegionPageDTO();
        dto.setPageNum((long) pageable.getPageNumber() + 1);
        dto.setPageSize((long) pageable.getPageSize());

        ResponseWrap<PageVo<RegionPageVO>> page = regionApi.page(dto);
        if (null != page) {
            if (HttpStatus.OK.value() == page.getCode()) {
                return new PageImpl<>(page.getData().getData().stream().map(Organization::parseRegion).collect(Collectors.toList()), pageable, page.getData().getTotal());
            }
        }
        return new PageImpl<Organization>(new ArrayList<>(), PageRequest.of(dto.getPageNum().intValue(), dto.getPageSize().intValue()), 0L);
    }


//    @Override
//    public void update(Organization model) {
//        organizationRepository.saveAndFlush(model);
//        sqLiteDatabaseService.update(model);
//    }
//
//
//    @Override
//    public void saveAll(List<Organization> list) {
//
//        organizationRepository.saveAll(list);
//        sqLiteDatabaseService.createDatabaseNotify();
//    }
//
//    @Override
//    public List<Organization> queryChildList(String code) {
//        return organizationRepository.queryChildList(code);
//    }

}
