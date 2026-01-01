package cn.acheng1314.trans.dto;

import com.baomidou.mybatisplus.extension.activerecord.Model;
import lombok.Data;

@Data
public class TransVipConfigDetailsDTO extends Model<TransVipConfigDetailsDTO> {

    private String tag;     //设备标识
    private String regionId;//渠道id
}
