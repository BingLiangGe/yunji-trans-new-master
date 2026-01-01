package cn.acheng1314.user.vo;

import lombok.Data;


@Data
public class UserDiskBalanceVO {

    /**
     * 总量
     */
    private String totalSize;

    /**
     * 已用大小
     */
    private String usedSize;

    /**
     * 百分比
     */
    private String percentage;
}
