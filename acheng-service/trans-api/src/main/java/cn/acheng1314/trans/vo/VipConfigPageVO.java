package cn.acheng1314.trans.vo;


import lombok.Builder;
import lombok.Data;

@Builder
@Data
public class VipConfigPageVO {

    private Integer id;

    private String regionName;

    private String deviceTypeName;

    private String systemName;
}
