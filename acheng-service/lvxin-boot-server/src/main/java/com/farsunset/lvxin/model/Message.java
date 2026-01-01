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

import com.farsunset.lvxin.util.Constants;
import com.fasterxml.jackson.annotation.JsonIgnore;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;
import java.io.Serializable;

@Entity
@Table(name = Message.TABLE_NAME)
public class Message implements Serializable {
	public transient static final String TABLE_NAME = "t_lvxin_message";
	private transient static final long serialVersionUID = 1845362556725768545L;

	public transient static final String STATE_NOT_RECEIVED = "0";// 未接受
	public transient static final String STATE_RECEIVED = "1";// 已接收
	public transient static final String STATE_READ = "2";// 已读取

	@Id
	@Column(name = "id")
	private Long id;

	@Column(name = "sender", length = 64, nullable = false)
	private String sender;

	@Column(name = "receiver", length = 64, nullable = false)
	private String receiver;

	@Column(name = "title", length = 100)
	private String title;

	@Column(name = "content", length = 3200)
	private String content;

	@Column(name = "extra", length = 1000)
	private String extra;

	/**
	 * @see Constants.MessageAction
	 */
	@Column(name = "action", nullable = false)
	private String action;

	// 0: 未发送 1：已发送 2：已接收 3：已查看
	@Column(name = "state", length = 2,nullable = false)
	private String state;

	@Column(name = "format", length = 2)
	private String format;

	@Column(name = "timestamp", updatable = false, length = 13)
	private Long timestamp;

	public Message(){
		state = STATE_NOT_RECEIVED;
		format = Constants.MessageFormat.FORMAT_TEXT;
		timestamp = System.currentTimeMillis();
	}

	public String getExtra() {
		return extra;
	}

	public void setExtra(String extra) {
		this.extra = extra;
	}

	public String getSender() {
		return sender;
	}

	public void setSender(String sender) {
		this.sender = sender;
	}

	public String getReceiver() {
		return receiver;
	}

	public void setReceiver(String receiver) {
		this.receiver = receiver;
	}

	public String getTitle() {
		return title;
	}

	public void setTitle(String title) {
		this.title = title;
	}

	public String getContent() {
		return content;
	}

	public void setContent(String content) {
		this.content = content;
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getAction() {
		return action;
	}

	public void setAction(String action) {
		this.action = action;
	}

	public String getState() {
		return state;
	}

	public void setState(String state) {
		this.state = state;
	}

	public String getFormat() {
		return format;
	}

	public void setFormat(String format) {
		this.format = format;
	}

	public Long getTimestamp() {
		return timestamp;
	}

	public void setTimestamp(Long timestamp) {
		this.timestamp = timestamp;
	}

	// 是否为动作消息，无需记录，无需显示
	@JsonIgnore
	public boolean isActionMessage() {
		return action.startsWith("9");
	}

	@Override
	public String toString() {
		return "Message{" +
				"id=" + id +
				", sender='" + sender + '\'' +
				", receiver='" + receiver + '\'' +
				", title='" + title + '\'' +
				", content='" + content + '\'' +
				", extra='" + extra + '\'' +
				", action='" + action + '\'' +
				", state='" + state + '\'' +
				", format='" + format + '\'' +
				", timestamp=" + timestamp +
				'}';
	}
}
