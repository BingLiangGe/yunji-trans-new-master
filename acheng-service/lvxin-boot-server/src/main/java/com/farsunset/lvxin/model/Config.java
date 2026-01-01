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

@Entity
@Table(name = "t_lvxin_config")

/*
 * 系统配置
 */
public class Config implements Serializable {

	private transient static final long serialVersionUID = 1L;
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "id")
	private Long id;

	@Column(name = "name", length = 32,nullable = false)
	private String name;

	@Column(name = "value", length = 2000,nullable = false)
	private String value;

	@Column(name = "domain", length = 32,nullable = false)
	private String domain;

	@Column(name = "description", length = 200)
	private String description;


	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getValue() {
		return value;
	}

	public void setValue(String value) {
		this.value = value;
	}

	public String getDomain() {
		return domain;
	}

	public void setDomain(String domain) {
		this.domain = domain;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	@Override
	public String toString() {
		StringBuilder buffer = new StringBuilder();
		buffer.append("{");
		buffer.append("id:").append("'").append(id == null ? "" : id).append("'");
		buffer.append(",").append("domain:").append("'").append(domain == null ? "" : domain).append("'");
		buffer.append(",").append("name:").append("'").append(name == null ? "" : name).append("'");
		buffer.append(",").append("value:").append("'").append(value == null ? "" : value.replaceAll("\n", ""))
				.append("'");
		buffer.append(",").append("description:").append("'")
				.append(description == null ? "" : description.replaceAll("\n", "")).append("'");
		buffer.append("}");
		return buffer.toString();
	}

}
