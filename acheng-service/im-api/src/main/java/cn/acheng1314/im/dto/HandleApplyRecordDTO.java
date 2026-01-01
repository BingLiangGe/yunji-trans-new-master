package cn.acheng1314.im.dto;

import lombok.Data;

import java.io.Serializable;

@Data
public class HandleApplyRecordDTO implements Serializable {
    private String applyId;
    private Integer status; // -1拒绝 1 = 同意
}
