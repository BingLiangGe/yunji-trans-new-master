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
package com.farsunset.lvxin.service;

import com.farsunset.lvxin.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface UserService {

    void update(User user);

    void updateQuietly(User user);

    List<User> getAll();

    User get(String account);

    void save(User user);

    Page<User> queryPage(User user, Pageable page);

    void delete(String account);

    boolean isExist(String account);

    /**
     * 保存从模板导入的用户信息
     *
     * @param list
     * @return
     */
    void saveAll(List<User> list);

    /**
     * 统计部门下有几个成员
     *
     * @param code
     * @return
     */
    int countOrganizationMember(String code);

    void updateState(String account, String state);

    /**
     * 根据渠道查询所有用户
     *
     * @param code
     * @return
     */
    List<User> getUserListByCode(Integer code);

    /**
     * 查询好友用户信息
     *
     * @param friendAccount
     * @return
     */
    User queryFriendUserByAccount(String friendAccount);

    List<User> getUserList(List<String> accounts);
}
