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
package com.farsunset.lvxin.model.message.content;

import com.farsunset.lvxin.util.JSONUtils;

import java.util.ArrayList;
import java.util.List;

public class ContentAction113 {

    private List<String> account = new ArrayList<>();
    private long id;
    private String groupName;

    public ContentAction113(String account, long id, String groupName) {
        this.account.add(account);
        this.id = id;
        this.groupName = groupName;
    }

    public ContentAction113(List<String> account, long id, String groupName) {
        this.account.addAll(account);
        this.id = id;
        this.groupName = groupName;
    }

    @Override
    public String toString() {
        return JSONUtils.toJSONString(this);
    }

    public List<String> getAccount() {
        return account;
    }

    public void setAccount(List<String> account) {
        this.account = account;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getGroupName() {
        return groupName;
    }

    public void setGroupName(String groupName) {
        this.groupName = groupName;
    }


}
