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

import com.farsunset.lvxin.model.MicroServerMenu;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Repository
@Transactional
public interface MicroServerMenuRepository extends JpaRepository<MicroServerMenu, Long> {


	@Override
	@Modifying
	@Query("delete from MicroServerMenu  where  id  = ?1 or fid = ?1 ")
	void deleteById(Long id);

	@Modifying
	@Query("delete from MicroServerMenu  where  account  = ?1")
	void deleteByAccount(String account);

	@Query("from MicroServerMenu where account =?1 order by sort")
	List<MicroServerMenu> getList(String account);

	@Query("select count(id) > 0 from MicroServerMenu where account = ?2 and code =?3 and id <> ?1")
	boolean hasExistThisCode(long id, String account, String code);

	@Query("select count(id) > 0 from MicroServerMenu where account = ?1 and code =?2")
	boolean hasExistThisCode(String account, String code);

	@Query("from MicroServerMenu where fid =?1 order by sort")
	List<MicroServerMenu> queryChildList(Long fid);

	@Query("from MicroServerMenu where account =?1 and fid = null order by sort")
	List<MicroServerMenu> queryRootList(String account);

	@Query("select count(id)  from MicroServerMenu where  fid =?1")
	int countChild(Long fid);

	@Query("select count(id)  from MicroServerMenu where account = ?1 and type = " + MicroServerMenu.ACTION_ROOT)
	int countRoot(String account);

	@Query("select account from MicroServerMenu where id= ?1")
	String findAccount(long id);
}
