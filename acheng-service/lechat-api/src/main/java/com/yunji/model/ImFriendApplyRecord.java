package com.yunji.model;

import lombok.Data;

import java.util.Date;

@Data
public class ImFriendApplyRecord {
    private Integer id;

    private String uuid;

    private String accid;

    private String aIcon;

    private String aName;

    private String faccid;

    private String fIcon;

    private String fName;

    private Integer type;

    private String msg;

    private String remark;

    private Integer status;

    private Long joinTime;

    private String serverex;

    private Date createTime;

    private Date updateTime;

    private String fCountryCode;

}