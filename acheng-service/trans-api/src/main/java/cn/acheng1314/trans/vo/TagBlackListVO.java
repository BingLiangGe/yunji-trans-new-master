package cn.acheng1314.trans.vo;

import lombok.Data;

import javax.validation.constraints.NotNull;
import java.io.Serializable;

@Data
public class TagBlackListVO implements Serializable {

    /**
     * 设备编号
     */
    private String deviceTag;

    /**
     * 请求次数
     */
    private Long requestNum;

}
