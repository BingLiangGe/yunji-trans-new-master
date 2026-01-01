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
package com.farsunset.lvxin.model.vo;

import com.farsunset.lvxin.model.GroupMember;
import com.farsunset.lvxin.model.User;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;
import org.springframework.beans.BeanUtils;

import java.io.Serializable;


@Data
public class GroupMemberVO implements Serializable {

    private Long id;

    private long groupId;

    private String host;

    private Long timestamp;

    private String account;

    private Long userId;

    @JsonIgnore
    private String password;

    private String name;

    private String telephone;

    private String email;

    private Integer code;

    private String gender;

    private Integer grade;

    private String motto;

    private String feature;

    private String state;

    private Long userTimestamp;
    /**
     * 是否属于公司
     */
    private Boolean isCompany;

    /**
     * 乐聊能否添加所有人
     */
    private Boolean canAddAll;

    /**
     * 好友表后缀
     */
    private String tbSuffix;

    public static GroupMemberVO collect(GroupMember member, User user) {
        GroupMemberVO vo = new GroupMemberVO();
        BeanUtils.copyProperties(user, vo);
        BeanUtils.copyProperties(member, vo);
        vo.setUserId(user.getId());
        vo.setUserTimestamp(user.getTimestamp());
        return vo;
    }
}
