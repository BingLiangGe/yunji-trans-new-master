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
import java.util.List;

/*
 * 朋友圈文章实体
 */
@Entity
@Table(name = Moment.TABLE_NAME)
public class Moment implements Serializable {
	
	public transient static final String TABLE_NAME = "t_lvxin_moment";
	public transient final static String FORMAT_TEXT = "3";// 文字
	public transient final static String FORMAT_IMAGE = "0";// 单个图片
	public transient final static String FORMAT_LINK = "1";// 网址连接
	public transient final static String FORMAT_VIDEO = "2";// 视频
	public transient final static String FORMAT_MULTI_IMAGE = "4";// 多个图片

	private transient static final long serialVersionUID = 1L;
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "id")
	private Long id;

	@Column(name = "account", length = 32, nullable = false)
	private String account;

	@Column(name = "text", length = 1000, nullable = false)
	private String text;

	@Column(name = "content", length = 2000)
	private String content;

	@Column(name = "type", length = 2,nullable = false)
	private String type;
 
	@Column(name = "extra", length = 1000)
	private String extra;
	
	@Column(name = "timestamp", length = 13,nullable = false)
	private Long timestamp;

	@Transient
	private List<Comment> commentList;

	
 
	public String getText() {
		return text;
	}

	public void setText(String text) {
		this.text = text;
	}

	public String getContent() {
		return content;
	}

	public void setContent(String content) {
		this.content = content;
	}

	public String getExtra() {
		return extra;
	}

	public void setExtra(String extra) {
		this.extra = extra;
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getAccount() {
		return account;
	}

	public void setAccount(String account) {
		this.account = account;
	}

	public List<Comment> getCommentList() {
		return commentList;
	}

	public void setCommentList(List<Comment> commentList) {
		this.commentList = commentList;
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

}
