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

import com.farsunset.lvxin.model.Group;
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
public interface GroupRepository extends JpaRepository<Group, Long> {

    Page<Group> findAll(Specification<Group> sp, Pageable pageable);

    @Query("select g from Group as g left join GroupMember as m on g.id = m.groupId where m.account = ?1")
    List<Group> getRelevantList(String account);

    Group findFirstByName(String keyword);

    @Query("select u from Group as g,User as u where g.id = ?1 and u.account = g.founder")
    User queryFounder(long id);

    @Query("select id from Group where founder = ?1")
    List<Long> findIdList(String account);

    @Query("select name from Group where id = ?1")
    String findName(Long groupId);

    @Transactional
    @Modifying
    @Query("update Group set name = :name where id = :id")
    Integer updateGroupNameById(@Param("id") long id, @Param("name") String name);
}
