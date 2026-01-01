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
package com.farsunset.lvxin.model;

import cn.acheng1314.region.entity.Region;
import cn.acheng1314.region.vo.RegionPageVO;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;
import java.io.Serializable;

/*
 * 组织表
 */
//@Entity
//@Table(name = Organization.TABLE_NAME)
public class Organization implements Serializable {

    public transient static final String TABLE_NAME = "t_lvxin_organization";
    private transient static final long serialVersionUID = 4733464888738356502L;
    @Id
    @Column(name = "code", length = 32)
    private String code;

    @Column(name = "name", length = 32, nullable = false)
    private String name;

    @Column(name = "parentCode", length = 32)
    private String parentCode;

    @Column(name = "sort", length = 2)
    private Integer sort;

    /**
     * 是否自动添加好友
     */
    private Boolean autoRelationship = Boolean.TRUE;

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getParentCode() {
        return parentCode;
    }

    public void setParentCode(String parentCode) {
        this.parentCode = parentCode;
    }

    public Integer getSort() {
        return sort;
    }

    public void setSort(Integer sort) {
        this.sort = sort;
    }

    public Boolean getAutoRelationship() {
        return autoRelationship;
    }

    public void setAutoRelationship(Boolean autoRelationship) {
        this.autoRelationship = autoRelationship;
    }

    @Override
    public String toString() {
        return "{" +
                "code:" + "'" + (code == null ? "" : code) + "'" +
                "," + "name:" + "'" + (name == null ? "" : name) + "'" +
                "," + "parentCode:" + "'" + (parentCode == null ? "" : parentCode) + "'" +
                "," + "sort:" + "'" + sort + "'" +
                "}";
    }

    /**
     * 包装渠道信息到这边的组织，如果是企业用户，则自动添加好友
     *
     * @param region
     * @return
     */
    public static Organization parseRegion(Region region) {
        Organization organization = new Organization();
        organization.setCode(region.getId().toString());
        organization.setName(region.getName());
        organization.setParentCode(null);
        organization.setSort(region.getId());
        organization.setAutoRelationship(Boolean.TRUE.equals(region.getIsCompany()));
        return organization;
    }

    /**
     * 包装渠道信息到这边的组织，如果是企业用户，则自动添加好友
     *
     * @param region
     * @return
     */
    public static Organization parseRegion(RegionPageVO region) {
        Organization organization = new Organization();
        organization.setCode(region.getId().toString());
        organization.setName(region.getRegionName());
        organization.setParentCode(null);
        organization.setSort(region.getId());
        organization.setAutoRelationship(Boolean.TRUE.equals(region.getIsCompany()));
        return organization;
    }

}
