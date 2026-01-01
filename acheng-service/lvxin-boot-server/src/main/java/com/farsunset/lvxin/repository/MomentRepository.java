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

import com.farsunset.lvxin.model.Moment;
import com.farsunset.lvxin.model.MomentRule;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Repository
@Transactional
public interface MomentRepository extends JpaRepository<Moment, Long> {

	Page<Moment> findAll(Specification<Moment> sp, Pageable pageable);

	@Modifying
	@Query("delete  from Moment where  account  = ?1")
	void deleteByAccount(String account);

	@Query("from Moment where account = ?1 ")
	List<Moment> queryList(String account);

	@Query(nativeQuery = true, value = "select * from " + Moment.TABLE_NAME
			+ " WHERE account not in (SELECT target FROM " + MomentRule.TABLE_NAME
			+ " WHERE source = ?1 AND type = " + MomentRule.TYPE_1 + " UNION SELECT source FROM "
			+ MomentRule.TABLE_NAME + " WHERE target = ?1 AND type = " + MomentRule.TYPE_0
			+ "  ) order by timestamp desc ")
	Page<Moment> queryTimelineByPage(String account, Pageable pageable);
}
