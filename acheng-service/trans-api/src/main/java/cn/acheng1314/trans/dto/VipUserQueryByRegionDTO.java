package cn.acheng1314.trans.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
@NoArgsConstructor
@AllArgsConstructor
@Data
public class VipUserQueryByRegionDTO {

    private Integer regionId;

    private String userId;
}
