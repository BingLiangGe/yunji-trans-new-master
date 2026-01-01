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
package com.farsunset.lvxin.model.dto;

import com.alibaba.fastjson.JSONObject;
import org.springframework.http.HttpStatus;

import java.util.List;

public class BaseResult {
    private int code = HttpStatus.OK.value();
    private String message;
    private Object data;
    private List<?> dataList;
    private Page page;
    private String token;

    public static BaseResult make() {
        return new BaseResult();
    }

    public static BaseResult make(int code) {
        BaseResult result = new BaseResult();
        result.setCode(code);
        return result;
    }

    public static BaseResult makeData(Object data) {
        BaseResult result = new BaseResult();
        result.setData(data);
        return result;
    }

    public static BaseResult makeDataList(List<?> dataList) {
        BaseResult result = new BaseResult();
        result.setDataList(dataList);
        return result;
    }

    public int getCode() {
        return code;
    }

    public void setCode(int code) {
        this.code = code;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public Object getData() {
        return data;
    }

    public void setData(Object data) {
        this.data = data;
    }

    public List<?> getDataList() {
        return dataList;
    }

    public void setDataList(List<?> dataList) {
        this.dataList = dataList;
    }

    public Page getPage() {
        return page;
    }

    public void setPage(Page page) {
        this.page = page;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    @Override
    public String toString() {
        return JSONObject.toJSONString(this);
    }
}
