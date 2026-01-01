package com.farsunset.lvxin.dto;

import java.io.Serializable;
import java.util.List;

/**
 * 根据id列表批量处理消息请求包装
 */
public class BatchMessageIdDTO implements Serializable {
    private List<String> ids;

    public List<String> getIds() {
        return ids;
    }

    public void setIds(List<String> ids) {
        this.ids = ids;
    }

    @Override
    public String toString() {
        return "BatchMessageIdDTO{" +
                "ids=" + ids +
                '}';
    }
}
