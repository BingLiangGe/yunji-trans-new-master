package cn.acheng1314.device.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


@AllArgsConstructor
@NoArgsConstructor
@Builder
@Data
public class CloudManagerMatchUserDTO {

    private String mobile;

    private String username;

    private String imgUrl;

    private String userId;

    //是否有绑定记录
    private boolean hasMatch = false;

}
