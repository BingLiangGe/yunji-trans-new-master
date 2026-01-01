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
package com.farsunset.lvxin.model;


import org.apache.commons.lang3.StringUtils;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Arrays;
import java.util.LinkedList;
import java.util.List;

/*
 * 用户标签
 */
@Entity
@Table(name = "t_lvxin_tag")
public class Tag implements Serializable {
	private transient static final long serialVersionUID = 4733464888738356502L;
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "id")
	private Long id;
	 
	@Column(name = "source", length = 32,nullable = false)
	private String source;
	
	@Column(name = "account",length = 1000,nullable = false)
	private String account;
	
	@Column(name = "name",length = 20,nullable = false)
	private String name;

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getSource() {
		return source;
	}

	public void setSource(String source) {
		this.source = source;
	}

	public String getAccount() {
		return account;
	}

	public void setAccount(String account) {
		this.account = account;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public List<String> getAccountList(){
		LinkedList<String> linkedList = new LinkedList<>();
		if (account == null || account.trim().isEmpty()){
			return linkedList;
		}
		linkedList.addAll(Arrays.asList(account.split(",")));
		return linkedList;
	}

	public void addAccountList(List<String> accountList) {
		List<String> list = getAccountList();
		list.addAll(accountList);
		this.account = StringUtils.join(list,",");
	}

	public void delAccountList(List<String> accountList) {
		List<String> list = getAccountList();
		list.removeAll(accountList);
		if (list.isEmpty()){
			account = null;
			return;
		}
		this.account = StringUtils.join(list,",");
	}
}
