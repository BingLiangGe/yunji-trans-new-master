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

import javax.persistence.*;
import java.io.Serializable;
import java.util.Set;

/*
 * 公众账号
 */
@Entity
@Table(name = "t_lvxin_microserver")
public class MicroServer implements Serializable {

    private transient static final long serialVersionUID = 1L;

    public transient static final String STATE_NORMAL = "0";

    public transient static final String STATE_DISABLE = "1";


    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "account", length = 32,unique = true,nullable = false)
    private String account;

    @Column(name = "description", length = 320)
    private String description;

    @Column(name = "name", length = 20,nullable = false)
    private String name;

    @Column(name = "website", length = 320)
    private String website;

    @Column(name = "greet", length = 320)
    private String greet;

    @Column(name = "url", length = 320)
    private String url;

    @Column(name = "timestamp", length = 13,nullable = false)
    private Long timestamp;

    @Column(name = "state", length = 2)
    private String state;

    @Transient
    private Set<MicroServerMenu> menuList;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getAccount() {
        return account;
    }

    public void setAccount(String account) {
        this.account = account;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getGreet() {
        return greet;
    }

    public void setGreet(String greet) {
        this.greet = greet;
    }

    public Set<MicroServerMenu> getMenuList() {
        return menuList;
    }

    public void setMenuList(Set<MicroServerMenu> menuList) {
        this.menuList = menuList;
    }

    public String getWebsite() {
        return website;
    }

    public void setWebsite(String website) {
        this.website = website;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public String getState() {
        return state;
    }

    public void setState(String state) {
        this.state = state;
    }

    public Long getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(Long timestamp) {
        this.timestamp = timestamp;
    }


}
