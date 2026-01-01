package com.farsunset.lvxin.model.vo;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

@Data
public class GroupsVO implements Serializable {
    private Long id;

    private String name;

    private String summary;

    private String category;

    private String founder;

    private Long timestamp;

    private List<GroupMemberVO> memberList;



    @Override
    public String toString() {
        return "Group{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", summary='" + summary + '\'' +
                ", category='" + category + '\'' +
                ", founder='" + founder + '\'' +
                ", timestamp=" + timestamp +
                ", memberList=" + memberList +
                '}';
    }
}
