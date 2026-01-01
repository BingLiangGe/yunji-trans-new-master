package cn.acheng1314.trans.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TransIpRecordAddDTO {

    private String ip;

    private Integer type;

    private String deviceTag;

    private String address;

    private Integer regionId;

    private String country;

    private String prov;

    private String city;

    private boolean needAddOnline;

}
