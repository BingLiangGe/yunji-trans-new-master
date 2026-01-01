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

import com.farsunset.lvxin.model.Subscriber;
import com.farsunset.lvxin.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Repository
@Transactional
public interface SubscriberRepository extends JpaRepository<Subscriber, String> {


	@Modifying
	@Query("delete from Subscriber where account= ?1 and target= ?2")
	void delete(String account, String target);

	@Modifying
	@Query("delete from Subscriber where target= ?1")
	void deleteByTarget(String target);

	@Modifying
	@Query("delete from Subscriber where account= ?1")
	void deleteByAccount(String account);

	@Query("select u from User as u left  join  Subscriber as s on s.account = u.account  where s.target = ?1 order by s.timestamp desc")
	List<User> findUserList(String target);

	@Query("select account from Subscriber where target = ?1")
	List<String> findAccountList(String target);

	@Query("select count(*) >0 from Subscriber where target = ?1 and account = ?2 ")
	boolean exists(String target,String account);

}
