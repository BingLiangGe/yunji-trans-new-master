package cn.acheng1314.trans.vo;

import com.baomidou.mybatisplus.extension.activerecord.Model;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@EqualsAndHashCode(callSuper = false)
@Data
public class TransVipConfigVO extends Model<TransVipConfigVO> {

    private Integer id;

    private Integer vipId;

    private String serviceCodes;    //服务ids

    private Integer regionId;    //渠道id

    private String regionName;  //渠道名

    private String deviceTypeIds; //服务设备类型ids

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
