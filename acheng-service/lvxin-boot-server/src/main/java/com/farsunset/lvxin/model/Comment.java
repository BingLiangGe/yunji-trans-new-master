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

/*
 * 评论实体
 */
@Entity
@Table(name = "t_lvxin_comment")
public class Comment implements Serializable {

	private transient static final long serialVersionUID = 1L;
	public transient static final String ACTION_0 = "0";// 回复文章
	public transient static final String ACTION_1 = "1";// 回复评论
	public transient static final String ACTION_2 = "2";// 点赞

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "id")
	private Long id;
	
	@Column(name = "targetId",nullable = false)
	private long targetId;
	
	@Column(name = "account", length = 32,nullable = false)
	private String account;
	
	@Column(name = "sourceId", length = 32)
	private String sourceId;
	
	@Column(name = "reply", length = 32)
	private String reply;
	
	@Column(name = "content", length = 320)
	private String content;
	
	@Column(name = "type", length = 2,nullable = false)
	private String type;
	
	@Column(name = "timestamp", length = 13,nullable = false)
	private Long timestamp;


	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public long getTargetId() {
		return targetId;
	}

	public void setTargetId(long targetId) {
		this.targetId = targetId;
	}

	public String getAccount() {
		return account;
	}

	public void setAccount(String account) {
		this.account = account;
	}

	public String getContent() {
		return content;
	}

	public void setContent(String content) {
		this.content = content;
	}

	public String getType() {
		return type;
	}

	public void setType(String type) {
		this.type = type;
	}

	public Long getTimestamp() {
		return timestamp;
	}

	public void setTimestamp(Long timestamp) {
		this.timestamp = timestamp;
	}

	public String getSourceId() {
		return sourceId;
	}

	public void setSourceId(String sourceId) {
		this.sourceId = sourceId;
	}

	public String getReply() {
		return reply;
	}

	public void setReply(String reply) {
		this.reply = reply;
	}

	
}
