package cn.acheng1314.trans.vo;

import cn.acheng1314.trans.entity.TransVipConfigDetails;
import lombok.Data;

import java.util.List;

@Data
public class TransVipConfigDetailsVO {

    private List<TransVipConfigDetails> vipService;
    private List<TransVipConfigDetails> userService;

}
