package com.farsunset.lvxin.model;


import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.io.Serializable;

public class UserFriendVo implements Serializable {
    private Long id;

    private String account;

    private String name;

    private String telephone;

    private String email;

    private Integer code;

    private String gender;

    private Integer grade;

    private String motto;

    private String feature;

    private String state;

    private Long timestamp;
    /**
     * 是否属于公司
     */
    @JsonProperty(value = "isCompany")
    private Boolean isCompany;

    /**
     * 乐聊能否添加所有人
     */
    private Boolean canAddAll;

    /**
     * 好友表后缀
     */
    private String tbSuffix;

    /**
     * 备注
     */
    private String remark;

    /**
     * 是否屏蔽（false:否，true：是）
     */
    private Boolean isRemind;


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

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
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

    public Integer getGrade() {
        return grade;
    }

    public void setGrade(Integer grade) {
        this.grade = grade;
    }

    public String getMotto() {
        return motto;
    }

    public void setMotto(String motto) {
        this.motto = motto;
    }

    public String getFeature() {
        return feature;
    }

    public void setFeature(String feature) {
        this.feature = feature;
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

    public Boolean getCompany() {
        return isCompany;
    }

    public void setCompany(Boolean company) {
        isCompany = company;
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

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

    public Boolean getRemind() {
        return isRemind;
    }

    public void setRemind(Boolean remind) {
        isRemind = remind;
    }

    @Override
    public String toString() {
        return "UserFriendVo{" +
                "id=" + id +
                ", account='" + account + '\'' +
                ", name='" + name + '\'' +
                ", telephone='" + telephone + '\'' +
                ", email='" + email + '\'' +
                ", code=" + code +
                ", gender='" + gender + '\'' +
                ", grade=" + grade +
                ", motto='" + motto + '\'' +
                ", feature='" + feature + '\'' +
                ", state='" + state + '\'' +
                ", timestamp=" + timestamp +
                ", isCompany=" + isCompany +
                ", canAddAll=" + canAddAll +
                ", tbSuffix='" + tbSuffix + '\'' +
                ", remark='" + remark + '\'' +
                ", isRemind=" + isRemind +
                '}';
    }
}
