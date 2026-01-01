package com.farsunset.lvxin.dto;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

@Data
public class AddMemberDTO implements Serializable {

    private Long groupId;

    private List<String> accounts;

}
