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

import com.fasterxml.jackson.annotation.JsonIgnore;

import javax.persistence.*;
import java.io.Serializable;

@Entity
@Table(name = User.TABLE_NAME)
public class User implements Serializable {

    private transient static final long serialVersionUID = 4733464888738356502L;

    public transient static final String TABLE_NAME = "t_lvxin_user";

    public transient static final String STATE_NORMAL = "0";

    public transient static final String STATE_DISABLE = "1";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "account", length = 32, unique = true, nullable = false)
    private String account;

    @Column(name = "password", length = 64, nullable = false)
    @JsonIgnore
    private String password;

    @Column(name = "name", length = 16, nullable = false)
    private String name;

    @Column(name = "telephone", length = 20)
    private String telephone;

    @Column(name = "email", length = 50)
    private String email;

    @Column(name = "code", length = 32)
    private Integer code;

    @Column(name = "gender", length = 1)
    private String gender;

    @Column(name = "grade")
    private Integer grade;

    @Column(name = "motto", length = 200)
    private String motto;

    @Column(name = "feature", length = 32)
    private String feature;

    @Column(name = "state", length = 1, nullable = false)
    private String state;

    @Column(name = "timestamp", length = 13, nullable = false)
    private Long timestamp;
    /**
     * 是否属于公司
     */
    @Column(name = "is_company", length = 1, nullable = false)
    private Boolean isCompany;

    /**
     * 乐聊能否添加所有人
     */
    @Column(name = "can_add_all", length = 1, nullable = false)
    private Boolean canAddAll;

    /**
     * 好友表后缀
     */
    @Column(name = "tb_suffix", length = 12, nullable = false)
    private String tbSuffix;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getMotto() {
        return motto;
    }

    public void setMotto(String motto) {
        this.motto = motto;
    }

    public String getAccount() {
        return account;
    }

    public Integer getGrade() {
        return grade;
    }

    public void setGrade(Integer grade) {
        this.grade = grade;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setAccount(String account) {
        this.account = account;
    }

    public String getFeature() {
        return feature;
    }

    public void setFeature(String feature) {
        this.feature = feature;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getTelephone() {
        return telephone;
    }

    public void setTelephone(String telephone) {
        this.telephone = telephone;
    }

    public Long getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(Long timestamp) {
        this.timestamp = timestamp;
    }

    public Integer getCode() {
        return code;
    }

    public void setCode(Integer code) {
        this.code = code;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public String getState() {
        return state;
    }

    public void setState(String state) {
        this.state = state;
    }

    public boolean isDisabled() {
        return STATE_DISABLE.equals(state);
    }

    public Boolean getIsCompany() {
        return isCompany;
    }

    public void setIsCompany(Boolean isCompany) {
        this.isCompany = isCompany;
    }

    public Boolean getCanAddAll() {
        return canAddAll;
    }

    public void setCanAddAll(Boolean canAddAll) {
        this.canAddAll = canAddAll;
    }

    public String getTbSuffix() {
        return tbSuffix;
    }

    public void setTbSuffix(String tbSuffix) {
        this.tbSuffix = tbSuffix;
    }

    @Override
    public String toString() {
        return "{" +
                "account:" + "'" + (account == null ? "" : account) + "'" +
                "," + "name:" + "'" + (name == null ? "" : name) + "'" +
                "," + "telephone:" + "'" + (telephone == null ? "" : telephone) + "'" +
                "," + "code:" + "'" + (code == null ? "" : code) + "'" +
                "," + "gender:" + "'" + (gender == null ? "" : gender) + "'" +
                "," + "email:" + "'" + (email == null ? "" : email) + "'" +
                "," + "isCompany:" + "'" + (isCompany == null ? "" : isCompany) + "'" +
                "," + "canAddAll:" + "'" + (canAddAll == null ? "" : canAddAll) + "'" +
                "," + "tbSuffix:" + "'" + (tbSuffix == null ? "" : tbSuffix) + "'" +
                "}";
    }

}
