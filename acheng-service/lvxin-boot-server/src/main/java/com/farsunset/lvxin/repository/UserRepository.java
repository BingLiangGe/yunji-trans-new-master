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
package com.farsunset.lvxin.repository;

import com.farsunset.lvxin.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Repository
@Transactional
public interface UserRepository extends JpaRepository<User, String> {

    Page<User> findAll(Specification<User> sp, Pageable pageable);

    int countByCode(String code);

    @Query("select u.account from User as u")
    List<String> findAccountList();

    @Query("select name from User where account = ?1")
    String findName(String account);

    @Query("from User where account = ?1")
    User findOne(String account);

    @Modifying
    @Query("delete from User where account = ?1")
    void delete(String account);

    @Query("select count(*) from User where account = ?1")
    long count(String account);

    @Query("from User where code = ?1 order by timestamp desc")
    List<User> getUserListByCode(Integer code);

    @Query("from User where account = ?1 and canAddAll = true")
    User queryFriendUserByAccount(String friendAccount);

    @Query("from User where account in (:acctounts) order by timestamp desc")
    List<User> findAllByAcctounts(@Param("acctounts") List<String> accounts);

}
