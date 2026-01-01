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

import javax.persistence.*;
import java.io.Serializable;
import java.util.Objects;

/*
 * 公众账号菜单
 */
@Entity
@Table(name = "t_lvxin_microserver_menu")
public class MicroServerMenu implements Serializable {

	public transient final static int ACTION_ROOT = 0;
	public transient final static int ACTION_WEB = 1;
	public transient final static int ACTION_API = 2;
	public transient final static int ACTION_TEXT = 3;
	private transient static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "id")
	private Long id;

	@Column(name = "fid")
	private Long fid;

	@Column(name = "account", length = 32,nullable = false)
	private String account;

	@Column(name = "name", length = 20,nullable = false)
	private String name;

	@Column(name = "code", length = 32,nullable = false)
	private String code;
	 
	@Column(name = "type", length = 2,nullable = false)
	private int type;

	@Column(name = "content", length = 1024)
	private String content;

	@Column(name = "sort")
	private int sort;

	
   
	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public Long getFid() {
		return fid;
	}

	public void setFid(Long fid) {
		this.fid = fid;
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

	public String getCode() {
		return code;
	}

	public void setCode(String code) {
		this.code = code;
	}
	 

	public int getType() {
		return type;
	}

	public void setType(int type) {
		this.type = type;
	}

	public String getContent() {
		return content;
	}

	public void setContent(String content) {
		this.content = content;
	}

	public int getSort() {
		return sort;
	}

	public void setSort(int sort) {
		this.sort = sort;
	}

	@Override
	public int hashCode() {
		return getClass().hashCode();
	}

	@Override
	public boolean equals(Object o) {
		if (o instanceof MicroServerMenu) {
			MicroServerMenu target = (MicroServerMenu) o;
			return Objects.equals(target.id, id);
		}
		return false;
	}

}
