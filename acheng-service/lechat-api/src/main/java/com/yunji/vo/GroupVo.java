package com.yunji.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class GroupVo {
    private String groupUuid;
    private String tid;
    private String tname;
    private String announcement;
    private String intro;
    private Integer magree;
    private Integer joinmode;
    private String groupIcon;
    private String owner;
    private Integer memberCount;
    private Date createTime;
    private List<UserInfoVo> list;

    private Boolean blockStatus;

}
