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

import com.farsunset.lvxin.model.MomentRule;
import com.farsunset.lvxin.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Repository
@Transactional
public interface MomentRuleRepository extends JpaRepository<MomentRule, String> {

	@Query(nativeQuery = true, value = "select account from " + User.TABLE_NAME
			+ " WHERE account not in (SELECT target FROM " + MomentRule.TABLE_NAME
			+ " WHERE source = ?1 AND type = " + MomentRule.TYPE_0 + " UNION SELECT source FROM "
			+ MomentRule.TABLE_NAME + " WHERE target = ?1 AND type = " + MomentRule.TYPE_1
			+ "  ) AND account != ?1")
	List<String> queryFilteredList(String source);

	@Query("from MomentRule as m where source =?1")
	List<MomentRule> queryList(String source);

	@Query("select count(id) > 0  from MomentRule as m where source =?1 and target =?2 and type = "
			+ MomentRule.TYPE_0)
	boolean isBeLimiting(String source, String target);

	@Modifying
	@Query("delete from MomentRule where source =?1 and target=?2 and type = ?3")
	void delete(String source, String target, int type);
}
